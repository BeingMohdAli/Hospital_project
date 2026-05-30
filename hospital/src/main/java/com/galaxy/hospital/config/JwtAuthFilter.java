package com.galaxy.hospital.config;


import com.galaxy.hospital.doctor.entity.Doctor;
import com.galaxy.hospital.doctor.repository.DoctorRepository;
import com.galaxy.hospital.patient.entity.Patient;
import com.galaxy.hospital.patient.repository.PatientRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        String email = jwtService.extractEmail(token);

        if (email != null &&
                SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

            // Check patient first
            Optional<Patient> patient =
                    patientRepository.findByEmail(email);

            if (patient.isPresent() &&
                    jwtService.isTokenValid(token, email)) {
                setAuthentication(token, email, request);
            } else {
                // Check doctor
                Optional<Doctor> doctor =
                        doctorRepository.findByEmail(email);
                if (doctor.isPresent() &&
                        jwtService.isTokenValid(token, email)) {
                    setAuthentication(token, email, request);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private void setAuthentication(String token, String email,
                                   HttpServletRequest request) {
        String role = jwtService.extractRole(token);
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        Collections.singletonList(
                                new SimpleGrantedAuthority("ROLE_" + role))
                );
        authToken.setDetails(
                new WebAuthenticationDetailsSource()
                        .buildDetails(request)
        );
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }
}