package com.galaxy.hospital.doctor.contoller;

import com.galaxy.hospital.doctor.dto.DoctorResponse;
import com.galaxy.hospital.doctor.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/doctor")
public class DoctorController {


    private final DoctorService doctorService;
    @GetMapping("/all")
    @PreAuthorize("hasRole('PATIENT')")

    public List<DoctorResponse> getAllDoctors(){
        return doctorService.getAllDoctors();
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PATIENT')")

    public ResponseEntity<DoctorResponse> getDoctorById(@PathVariable UUID id){
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }


    @GetMapping("/specialization/{specialization}")
    @PreAuthorize("hasRole('PATIENT')")

    public ResponseEntity<List<DoctorResponse>> getDoctorBySpecialization(@PathVariable String specialization){
        return ResponseEntity.ok(doctorService.getDoctorBySpecialization(specialization));
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/profile")
    public ResponseEntity<DoctorResponse> getDoctorProfile() {
        return ResponseEntity.ok(doctorService.getDoctorProfile());
    }

}
