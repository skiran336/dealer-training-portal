package com.dealertraining.backend.service;

import com.dealertraining.backend.model.Certification;
import com.dealertraining.backend.model.Employee;
import com.dealertraining.backend.repository.CertificationRepository;
import com.dealertraining.backend.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CertificationService {

    private final CertificationRepository certificationRepository;
    private final EmployeeRepository employeeRepository;

    public CertificationService(CertificationRepository certificationRepository, EmployeeRepository employeeRepository) {
        this.certificationRepository = certificationRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Certification> myCertifications(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + email));
        return certificationRepository.findByEmployeeId(employee.getId());
    }
}
