package com.galaxy.hospital.patient.dto;

import com.galaxy.hospital.common.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponse {
    private UUID id;
    private String name;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private Role role;
    private LocalDateTime createdAt;


}
