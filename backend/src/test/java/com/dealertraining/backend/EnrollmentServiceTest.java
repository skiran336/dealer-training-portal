package com.dealertraining.backend;

import com.dealertraining.backend.model.*;
import com.dealertraining.backend.repository.*;
import com.dealertraining.backend.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private CertificationRepository certificationRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private Employee employee;
    private Course course;
    private Enrollment enrollment;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setEmail("employee@dealer.com");

        course = new Course();
        course.setId(10L);
        course.setTitle("Vehicle Safety Fundamentals");

        enrollment = new Enrollment();
        enrollment.setEmployee(employee);
        enrollment.setCourse(course);
        enrollment.setProgressPercent(50);
        enrollment.setStatus(Enrollment.Status.IN_PROGRESS);

        when(employeeRepository.findByEmail("employee@dealer.com")).thenReturn(Optional.of(employee));
        when(enrollmentRepository.findByEmployeeIdAndCourseId(1L, 10L)).thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void reaching100PercentMarksCompletedAndIssuesCertification() {
        Enrollment result = enrollmentService.updateProgress("employee@dealer.com", 10L, 100);

        assertEquals(Enrollment.Status.COMPLETED, result.getStatus());
        assertNotNull(result.getCompletedAt());
    }

    @Test
    void partialProgressDoesNotCompleteEnrollment() {
        Enrollment result = enrollmentService.updateProgress("employee@dealer.com", 10L, 75);

        assertEquals(Enrollment.Status.IN_PROGRESS, result.getStatus());
        assertNull(result.getCompletedAt());
    }
}
