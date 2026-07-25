package com.dealertraining.backend.controller;

import com.dealertraining.backend.dto.ProgressUpdateRequest;
import com.dealertraining.backend.model.Enrollment;
import com.dealertraining.backend.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/me")
    public ResponseEntity<List<Enrollment>> myEnrollments(Authentication auth) {
        return ResponseEntity.ok(enrollmentService.myEnrollments(auth.getName()));
    }

    @PostMapping("/{courseId}")
    public ResponseEntity<Enrollment> enroll(@PathVariable Long courseId, Authentication auth) {
        return ResponseEntity.ok(enrollmentService.enroll(auth.getName(), courseId));
    }

    @PutMapping("/{courseId}/progress")
    public ResponseEntity<Enrollment> updateProgress(@PathVariable Long courseId,
                                                       @Valid @RequestBody ProgressUpdateRequest request,
                                                       Authentication auth) {
        return ResponseEntity.ok(enrollmentService.updateProgress(auth.getName(), courseId, request.getProgressPercent()));
    }
}
