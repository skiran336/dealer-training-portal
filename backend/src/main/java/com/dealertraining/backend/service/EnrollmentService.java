package com.dealertraining.backend.service;

import com.dealertraining.backend.model.*;
import com.dealertraining.backend.repository.CertificationRepository;
import com.dealertraining.backend.repository.CourseRepository;
import com.dealertraining.backend.repository.EmployeeRepository;
import com.dealertraining.backend.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final CertificationRepository certificationRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                              EmployeeRepository employeeRepository,
                              CourseRepository courseRepository,
                              CertificationRepository certificationRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.certificationRepository = certificationRepository;
    }

    public List<Enrollment> myEnrollments(String email) {
        Employee employee = getEmployee(email);
        return enrollmentRepository.findByEmployeeId(employee.getId());
    }

    public Enrollment enroll(String email, Long courseId) {
        Employee employee = getEmployee(email);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + courseId));

        return enrollmentRepository.findByEmployeeIdAndCourseId(employee.getId(), courseId)
                .orElseGet(() -> {
                    Enrollment enrollment = new Enrollment();
                    enrollment.setEmployee(employee);
                    enrollment.setCourse(course);
                    return enrollmentRepository.save(enrollment);
                });
    }

    /**
     * Updates progress on an enrollment. When progress reaches 100%, the
     * enrollment is marked COMPLETED and a Certification is automatically
     * issued - mirrors the certification workflow STARS is built around.
     */
    public Enrollment updateProgress(String email, Long courseId, int progressPercent) {
        Employee employee = getEmployee(email);
        Enrollment enrollment = enrollmentRepository.findByEmployeeIdAndCourseId(employee.getId(), courseId)
                .orElseThrow(() -> new IllegalArgumentException("Not enrolled in this course."));

        enrollment.setProgressPercent(progressPercent);

        if (progressPercent >= 100 && enrollment.getStatus() != Enrollment.Status.COMPLETED) {
            enrollment.setStatus(Enrollment.Status.COMPLETED);
            enrollment.setCompletedAt(Instant.now());
            issueCertification(employee, enrollment.getCourse());
        }

        return enrollmentRepository.save(enrollment);
    }

    private void issueCertification(Employee employee, Course course) {
        Certification cert = new Certification();
        cert.setEmployee(employee);
        cert.setCourse(course);
        cert.setCertificateCode("CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        certificationRepository.save(cert);
    }

    private Employee getEmployee(String email) {
        return employeeRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + email));
    }
}
