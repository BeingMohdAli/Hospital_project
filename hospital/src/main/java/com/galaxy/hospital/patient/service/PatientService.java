package com.galaxy.hospital.patient.service;

import com.galaxy.hospital.config.JwtService;
import com.galaxy.hospital.patient.dto.PatientResponse;
import com.galaxy.hospital.patient.entity.Patient;
import com.galaxy.hospital.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final JwtService jwtService;

    public PatientResponse getPatientProfile() {

        // Get logged-in user's email
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        // Find patient in database
        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found")
                );

        // Convert entity to DTO
        return new PatientResponse(
                patient.getId(),
                patient.getName(),
                patient.getEmail(),
                patient.getPhone(),
                patient.getDateOfBirth(),
                patient.getRole(),
                patient.getCreatedAt()
        );
    }
}