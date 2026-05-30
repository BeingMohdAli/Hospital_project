package com.galaxy.hospital.patient.contoller;

import com.galaxy.hospital.patient.dto.PatientResponse;
import com.galaxy.hospital.patient.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @GetMapping("/profile")
    public PatientResponse patientProfile() {

        return patientService.getPatientProfile();
    }
}