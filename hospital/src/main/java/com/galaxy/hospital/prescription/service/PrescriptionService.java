package com.galaxy.hospital.prescription.service;

import com.galaxy.hospital.appointment.entity.Appointment;
import com.galaxy.hospital.appointment.entity.AppointmentStatus;
import com.galaxy.hospital.appointment.repository.AppointmentRepository;
import com.galaxy.hospital.doctor.entity.Doctor;
import com.galaxy.hospital.doctor.repository.DoctorRepository;
import com.galaxy.hospital.patient.entity.Patient;
import com.galaxy.hospital.patient.repository.PatientRepository;
import com.galaxy.hospital.prescription.dto.IssuePrescriptionRequest;
import com.galaxy.hospital.prescription.dto.PrescriptionResponse;
import com.galaxy.hospital.prescription.entity.Prescription;
import com.galaxy.hospital.prescription.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    // Doctor issues prescription
    @Transactional
    public PrescriptionResponse issuePrescription(
            IssuePrescriptionRequest req) {

        String email = SecurityContextHolder
                .getContext().getAuthentication().getName();

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));

        Appointment appointment = appointmentRepository
                .findById(req.getAppointmentId())
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found"));

        // Only doctor of this appointment can issue prescription
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException("Not authorized");
        }

        // Appointment must be completed
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new RuntimeException(
                    "Can only issue prescription for completed appointments");
        }

        Prescription prescription = Prescription.builder()
                .appointment(appointment)
                .patient(appointment.getPatient())
                .doctor(doctor)
                .medicines(req.getMedicines())
                .dosage(req.getDosage())
                .instructions(req.getInstructions())
                .build();

        prescriptionRepository.save(prescription);

        return mapToResponse(prescription);
    }

    // Patient views their prescriptions
    public List<PrescriptionResponse> getMyPrescriptions() {
        String email = SecurityContextHolder
                .getContext().getAuthentication().getName();

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found"));

        return prescriptionRepository.findByPatientId(patient.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PrescriptionResponse mapToResponse(Prescription p) {
        return new PrescriptionResponse(
                p.getId(),
                p.getPatient().getName(),
                p.getDoctor().getName(),
                p.getMedicines(),
                p.getDosage(),
                p.getInstructions(),
                p.getCreatedAt()
        );
    }
}