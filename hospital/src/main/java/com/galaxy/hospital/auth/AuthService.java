package com.galaxy.hospital.auth;

import com.galaxy.hospital.config.JwtService;
import com.galaxy.hospital.doctor.dto.DoctorRegisterRequest;
import com.galaxy.hospital.doctor.entity.Doctor;
import com.galaxy.hospital.doctor.repository.DoctorRepository;
import com.galaxy.hospital.patient.dto.LoginRequest;
import com.galaxy.hospital.patient.dto.RegisterRequest;
import com.galaxy.hospital.patient.entity.Patient;
import com.galaxy.hospital.patient.repository.PatientRepository;
import com.galaxy.hospital.common.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Register patient
    public void registerPatient(RegisterRequest request) {
        if (patientRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Patient patient = Patient.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.PATIENT)
                .build();

        patientRepository.save(patient);
    }

    // Register doctor
    public void registerDoctor(DoctorRegisterRequest request) {
        if (doctorRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Doctor doctor = Doctor.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .password(passwordEncoder.encode(request.getPassword()))
                .specialization(request.getSpecialization())
                .qualification(request.getQualification())
                .yearsOfExperience(request.getYearsOfExperience())
                .role(Role.DOCTOR)
                .approved(false)
                .build();

        doctorRepository.save(doctor);
    }

    // Universal login
    public String login(LoginRequest request) {

        // Check patients first
        Optional<Patient> patient = patientRepository
                .findByEmail(request.getEmail());

        if (patient.isPresent()) {
            if (!passwordEncoder.matches(
                    request.getPassword(),
                    patient.get().getPassword())) {
                throw new RuntimeException("Invalid email or password");
            }
            return jwtService.generateToken(
                    patient.get().getEmail(),
                    patient.get().getRole().name(),
                    patient.get().getId().toString()
            );
        }

        // Check doctors
        Optional<Doctor> doctor = doctorRepository
                .findByEmail(request.getEmail());

        if (doctor.isPresent()) {
            if (!passwordEncoder.matches(
                    request.getPassword(),
                    doctor.get().getPassword())) {
                throw new RuntimeException("Invalid email or password");
            }
            return jwtService.generateToken(
                    doctor.get().getEmail(),
                    doctor.get().getRole().name(),
                    doctor.get().getId().toString()
            );
        }

        throw new RuntimeException("Invalid email or password");
    }
}