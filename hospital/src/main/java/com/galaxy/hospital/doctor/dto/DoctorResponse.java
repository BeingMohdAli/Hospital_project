package com.galaxy.hospital.doctor.dto;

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
public class DoctorResponse {
        private UUID id;
        private String name;
        private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private int yearsOfExperience;
        private String qualification;
        private String specialization;
        private boolean approved;
        private Role role;
        private LocalDateTime createdAt;
}
