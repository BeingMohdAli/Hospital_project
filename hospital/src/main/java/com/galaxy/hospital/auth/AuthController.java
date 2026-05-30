package com.galaxy.hospital.auth;

import com.galaxy.hospital.doctor.dto.DoctorRegisterRequest;
import com.galaxy.hospital.patient.dto.LoginRequest;
import com.galaxy.hospital.patient.dto.RegisterRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/patient")
    public ResponseEntity<Map<String, String>> registerPatient(
            @Valid @RequestBody RegisterRequest request) {
        authService.registerPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message",
                        "Patient registered successfully. Please login."));
    }

    @PostMapping("/register/doctor")
    public ResponseEntity<Map<String, String>> registerDoctor(
            @Valid @RequestBody DoctorRegisterRequest request) {
        authService.registerDoctor(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message",
                        "Doctor registered successfully. Awaiting admin approval."));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(Map.of("token", token));
    }
}