package com.galaxy.hospital.doctor.service;

import com.galaxy.hospital.doctor.dto.DoctorResponse;

import com.galaxy.hospital.doctor.entity.Doctor;
import com.galaxy.hospital.doctor.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorRepository doctorRepository;

    public List<DoctorResponse> getAllDoctors() {
        return doctorRepository.findByApproved(true)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private DoctorResponse mapToResponse(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getName(),
                doctor.getEmail(),
                doctor.getPhone(),
                doctor.getDateOfBirth(),
                doctor.getYearsOfExperience(),
                doctor.getQualification(),
                doctor.getSpecialization(),
                doctor.isApproved(),
                doctor.getRole(),
                doctor.getCreatedAt()
        );
    }

    public DoctorResponse getDoctorById(UUID id) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow(() ->
                        new RuntimeException("Doctor not found"));
        return mapToResponse(doctor);
    }

    public List<DoctorResponse> getDoctorBySpecialization(String specialization) {
        return doctorRepository.findBySpecialization(specialization).stream()
                .map(this::mapToResponse).collect(Collectors.toList());

    }

    public DoctorResponse getDoctorProfile() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));

        return mapToResponse(doctor);
    }

}