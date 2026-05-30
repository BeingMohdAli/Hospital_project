package com.galaxy.hospital.prescription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class IssuePrescriptionRequest {

    @NotNull(message = "Appointment ID is required")
    private UUID appointmentId;

    @NotBlank(message = "Medicines are required")
    private String medicines;

    @NotBlank(message = "Dosage is required")
    private String dosage;

    private String instructions;
}