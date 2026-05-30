package com.galaxy.hospital.prescription.controller;

import com.galaxy.hospital.prescription.dto.IssuePrescriptionRequest;
import com.galaxy.hospital.prescription.dto.PrescriptionResponse;
import com.galaxy.hospital.prescription.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping("/issue")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<PrescriptionResponse> issuePrescription(
            @Valid @RequestBody IssuePrescriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prescriptionService.issuePrescription(request));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<PrescriptionResponse>> getMyPrescriptions() {
        return ResponseEntity.ok(
                prescriptionService.getMyPrescriptions());
    }
}