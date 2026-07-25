package com.dealertraining.backend.service;

import com.dealertraining.backend.dto.CourseRequest;
import com.dealertraining.backend.model.Course;
import com.dealertraining.backend.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> listActiveCourses() {
        return courseRepository.findByActiveTrue();
    }

    public Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
    }

    public Course createCourse(CourseRequest request) {
        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory());
        course.setDurationMinutes(request.getDurationMinutes());
        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, CourseRequest request) {
        Course course = getCourse(id);
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory());
        course.setDurationMinutes(request.getDurationMinutes());
        return courseRepository.save(course);
    }

    public void deactivateCourse(Long id) {
        Course course = getCourse(id);
        course.setActive(false);
        courseRepository.save(course);
    }
}
