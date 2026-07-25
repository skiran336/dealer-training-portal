package com.dealertraining.backend.controller;

import com.dealertraining.backend.model.Certification;
import com.dealertraining.backend.service.CertificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/certifications")
public class CertificationController {

    private final CertificationService certificationService;

    public CertificationController(CertificationService certificationService) {
        this.certificationService = certificationService;
    }

    @GetMapping("/me")
    public ResponseEntity<List<Certification>> myCertifications(Authentication auth) {
        return ResponseEntity.ok(certificationService.myCertifications(auth.getName()));
    }
}
