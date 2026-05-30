package com.galaxy.hospital.doctor.repository;

import com.galaxy.hospital.doctor.dto.DoctorResponse;
import com.galaxy.hospital.doctor.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {


    Optional<Doctor> findByEmail(String email);
    List<Doctor> findBySpecialization(String specialization);
    boolean existsByEmail(String email);
    List<Doctor> findByApproved(boolean approved);

}
