package com.galaxy.hospital.admin.controller;

import com.galaxy.hospital.appointment.dto.AppointmentResponse;
import com.galaxy.hospital.doctor.dto.DoctorResponse;
import com.galaxy.hospital.patient.dto.PatientResponse;
import com.galaxy.hospital.admin.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ─── Doctor endpoints ─────────────────────────────────

    @GetMapping("/doctors/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DoctorResponse>> getPendingDoctors() {
        return ResponseEntity.ok(adminService.getPendingDoctors());
    }

    @GetMapping("/doctors/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @PutMapping("/doctors/{doctorId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> approveDoctor(
            @PathVariable UUID doctorId) {
        adminService.approveDoctor(doctorId);
        return ResponseEntity.ok(
                Map.of("message", "Doctor approved successfully"));
    }

    @PutMapping("/doctors/{doctorId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> rejectDoctor(
            @PathVariable UUID doctorId) {
        adminService.rejectDoctor(doctorId);
        return ResponseEntity.ok(
                Map.of("message", "Doctor rejected successfully"));
    }

    // ─── Patient endpoints ────────────────────────────────

    @GetMapping("/patients/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PatientResponse>> getAllPatients() {
        return ResponseEntity.ok(adminService.getAllPatients());
    }

    // ─── Appointment endpoints ────────────────────────────

    @GetMapping("/appointments/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments() {
        return ResponseEntity.ok(adminService.getAllAppointments());
    }
}