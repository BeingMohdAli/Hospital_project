package com.galaxy.hospital.admin.service;

import com.galaxy.hospital.appointment.dto.AppointmentResponse;
import com.galaxy.hospital.appointment.entity.Appointment;
import com.galaxy.hospital.appointment.repository.AppointmentRepository;
import com.galaxy.hospital.doctor.dto.DoctorResponse;
import com.galaxy.hospital.doctor.entity.Doctor;
import com.galaxy.hospital.doctor.repository.DoctorRepository;
import com.galaxy.hospital.patient.dto.PatientResponse;
import com.galaxy.hospital.patient.entity.Patient;
import com.galaxy.hospital.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    // ─── Doctor Management ───────────────────────────────

    public List<DoctorResponse> getPendingDoctors() {
        return doctorRepository.findByApproved(false)
                .stream()
                .map(this::mapDoctorToResponse)
                .collect(Collectors.toList());
    }

    public List<DoctorResponse> getAllDoctors() {
        return doctorRepository.findAll()
                .stream()
                .map(this::mapDoctorToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void approveDoctor(UUID doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));
        doctor.setApproved(true);
        doctorRepository.save(doctor);
    }

    @Transactional
    public void rejectDoctor(UUID doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));
        doctor.setApproved(false);
        doctorRepository.save(doctor);
    }

    // ─── Patient Management ──────────────────────────────

    public List<PatientResponse> getAllPatients() {
        return patientRepository.findAll()
                .stream()
                .map(this::mapPatientToResponse)
                .collect(Collectors.toList());
    }

    // ─── Appointment Management ──────────────────────────

    public List<AppointmentResponse> getAllAppointments() {
        return appointmentRepository.findAll()
                .stream()
                .map(this::mapAppointmentToResponse)
                .collect(Collectors.toList());
    }

    // ─── Mapping methods ─────────────────────────────────

    private DoctorResponse mapDoctorToResponse(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getName(),
                doctor.getEmail(),
                doctor.getPhone(),
                doctor.getDateOfBirth(),
                doctor.getYearsOfExperience(),
                doctor.getQualification(),
                doctor.getSpecialization(),
                doctor.isApproved(),
                doctor.getRole(),
                doctor.getCreatedAt()
        );
    }

    private PatientResponse mapPatientToResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getName(),
                patient.getEmail(),
                patient.getPhone(),
                patient.getDateOfBirth(),
                patient.getRole(),
                patient.getCreatedAt()
        );
    }

    private AppointmentResponse mapAppointmentToResponse(
            Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatient().getName(),
                appointment.getDoctor().getName(),
                appointment.getDoctor().getSpecialization(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getNotes()
        );
    }
}