package com.galaxy.hospital.doctor.entity;
import com.galaxy.hospital.common.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(name="doctors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class Doctor {
        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;

        @Column(nullable = false)
        private String name;

        @Column(nullable = false, unique = true)
        private String email;

        @Column(nullable = false)
        private String password;

        @Column(nullable = false)
        private String phone;

        @Column(nullable = false)
        private LocalDate dateOfBirth;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private Role role;

        @CreationTimestamp
        private LocalDateTime createdAt;

        @Column(nullable = false)
        private String specialization;

        @Column(nullable = false)
        private String qualification;

        @Column(nullable = false)
        private int yearsOfExperience;

        @Column(name = "is_approved",nullable = false)
        private boolean approved;
    }



