package com.dealertraining.backend.config;

import com.dealertraining.backend.model.Course;
import com.dealertraining.backend.model.Employee;
import com.dealertraining.backend.repository.CourseRepository;
import com.dealertraining.backend.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a demo admin account and a few courses on startup so the app is
 * immediately explorable without manual setup. Safe to remove for a real
 * deployment.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(EmployeeRepository employeeRepository, CourseRepository courseRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!employeeRepository.existsByEmail("admin@dealertraining.com")) {
            Employee admin = new Employee();
            admin.setFullName("Admin User");
            admin.setEmail("admin@dealertraining.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Employee.Role.ADMIN);
            employeeRepository.save(admin);
        }

        if (courseRepository.count() == 0) {
            courseRepository.save(course("Vehicle Safety Fundamentals", "Core safety procedures for dealership floor staff.", "Compliance", 45));
            courseRepository.save(course("Customer Experience Essentials", "Best practices for dealer-facing customer interactions.", "Sales", 30));
            courseRepository.save(course("Fleet Maintenance Basics", "Introductory maintenance and inspection workflow for fleet vehicles.", "Service", 60));
        }
    }

    private Course course(String title, String description, String category, int minutes) {
        Course c = new Course();
        c.setTitle(title);
        c.setDescription(description);
        c.setCategory(category);
        c.setDurationMinutes(minutes);
        return c;
    }
}
