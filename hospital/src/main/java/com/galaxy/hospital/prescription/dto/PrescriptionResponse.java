package com.galaxy.hospital.prescription.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionResponse {
    private UUID id;
    private String patientName;
    private String doctorName;
    private String medicines;
    private String dosage;
    private String instructions;
    private LocalDateTime createdAt;
}