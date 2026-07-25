package com.dealertraining.backend.service;

import com.dealertraining.backend.dto.AuthResponse;
import com.dealertraining.backend.dto.LoginRequest;
import com.dealertraining.backend.dto.RegisterRequest;
import com.dealertraining.backend.model.Employee;
import com.dealertraining.backend.repository.EmployeeRepository;
import com.dealertraining.backend.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        Employee employee = new Employee();
        employee.setFullName(request.getFullName());
        employee.setEmail(request.getEmail());
        employee.setPassword(passwordEncoder.encode(request.getPassword()));
        employee.setRole(Employee.Role.EMPLOYEE);
        employeeRepository.save(employee);

        String token = jwtUtil.generateToken(employee.getEmail(), employee.getRole().name());
        return new AuthResponse(token, employee.getFullName(), employee.getEmail(), employee.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        Employee employee = employeeRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password."));

        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new BadCredentialsException("Invalid email or password.");
        }

        String token = jwtUtil.generateToken(employee.getEmail(), employee.getRole().name());
        return new AuthResponse(token, employee.getFullName(), employee.getEmail(), employee.getRole().name());
    }
}
