package com.galaxy.hospital.prescription.repository;

import com.galaxy.hospital.prescription.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PrescriptionRepository
        extends JpaRepository<Prescription, UUID> {

    // Patient views all their prescriptions
    List<Prescription> findByPatientId(UUID patientId);

    // Doctor views all prescriptions they issued
    List<Prescription> findByDoctorId(UUID doctorId);

    // Get prescription by appointment
    List<Prescription> findByAppointmentId(UUID appointmentId);
}