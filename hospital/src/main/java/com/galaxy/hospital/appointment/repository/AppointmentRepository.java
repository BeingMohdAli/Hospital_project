package com.galaxy.hospital.appointment.repository;

import com.galaxy.hospital.appointment.entity.Appointment;
import com.galaxy.hospital.appointment.entity.AppointmentStatus;
import com.galaxy.hospital.doctor.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    // Check if slot already booked
    boolean existsByDoctorAndAppointmentDateAndAppointmentTimeAndStatusNot(
            Doctor doctor,
            LocalDate date,
            LocalTime time,
            AppointmentStatus status
    );

    // Patient views their appointments
    List<Appointment> findByPatientId(UUID patientId);

    // Doctor views their appointments
    List<Appointment> findByDoctorId(UUID doctorId);
}