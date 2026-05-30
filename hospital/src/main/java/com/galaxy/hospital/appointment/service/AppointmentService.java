package com.galaxy.hospital.appointment.service;

import com.galaxy.hospital.appointment.dto.AppointmentResponse;
import com.galaxy.hospital.appointment.dto.BookAppointmentRequest;
import com.galaxy.hospital.appointment.entity.Appointment;
import com.galaxy.hospital.appointment.entity.AppointmentStatus;
import com.galaxy.hospital.appointment.repository.AppointmentRepository;
import com.galaxy.hospital.doctor.entity.Doctor;
import com.galaxy.hospital.doctor.repository.DoctorRepository;
import com.galaxy.hospital.notification.event.AppointmentEvent;
import com.galaxy.hospital.notification.producer.NotificationProducer;
import com.galaxy.hospital.patient.entity.Patient;
import com.galaxy.hospital.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final NotificationProducer notificationProducer;

    @Transactional
    public AppointmentResponse bookAppointment(BookAppointmentRequest req) {

        // Get logged in patient
        String email = SecurityContextHolder
                .getContext().getAuthentication().getName();

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        // Get doctor
        Doctor doctor = doctorRepository.findById(req.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Check doctor is approved
        if (!doctor.isApproved()) {
            throw new RuntimeException("Doctor is not available");
        }

        // Check slot not already booked
        boolean slotTaken = appointmentRepository
                .existsByDoctorAndAppointmentDateAndAppointmentTimeAndStatusNot(
                        doctor,
                        req.getAppointmentDate(),
                        req.getAppointmentTime(),
                        AppointmentStatus.CANCELLED
                );

        if (slotTaken) {
            throw new RuntimeException(
                    "This slot is already booked. Please choose another time.");
        }

        // Save appointment
        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(req.getAppointmentDate())
                .appointmentTime(req.getAppointmentTime())
                .status(AppointmentStatus.SCHEDULED)
                .notes(req.getNotes())
                .build();

        appointmentRepository.save(appointment);
        notificationProducer.sendAppointmentBooked(
                new AppointmentEvent(
                        "BOOKED",
                        patient.getEmail(),
                        patient.getName(),
                        doctor.getName(),
                        doctor.getSpecialization(),
                        req.getAppointmentDate(),
                        req.getAppointmentTime()
                )
        );

        return mapToResponse(appointment);
    }

    // Patient views their appointments
    public List<AppointmentResponse> getMyAppointments() {
        String email = SecurityContextHolder
                .getContext().getAuthentication().getName();

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        return appointmentRepository.findByPatientId(patient.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Doctor views their appointments
    public List<AppointmentResponse> getDoctorAppointments() {
        String email = SecurityContextHolder
                .getContext().getAuthentication().getName();

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        return appointmentRepository.findByDoctorId(doctor.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Cancel appointment
    @Transactional
    public AppointmentResponse cancelAppointment(UUID appointmentId) {
        String email = SecurityContextHolder
                .getContext().getAuthentication().getName();

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        // Only patient who booked can cancel
        if (!appointment.getPatient().getEmail().equals(email)) {
            throw new RuntimeException("Not authorized to cancel");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel completed appointment");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
        notificationProducer.sendAppointmentCancelled(
                new AppointmentEvent(
                        "CANCELLED",
                        appointment.getPatient().getEmail(),
                        appointment.getPatient().getName(),
                        appointment.getDoctor().getName(),
                        appointment.getDoctor().getSpecialization(),
                        appointment.getAppointmentDate(),
                        appointment.getAppointmentTime()
                )
        );
        return mapToResponse(appointment);

    }

    private AppointmentResponse mapToResponse(Appointment a) {
        return new AppointmentResponse(
                a.getId(),
                a.getPatient().getName(),
                a.getDoctor().getName(),
                a.getDoctor().getSpecialization(),
                a.getAppointmentDate(),
                a.getAppointmentTime(),
                a.getStatus(),
                a.getNotes()
        );
    }
}