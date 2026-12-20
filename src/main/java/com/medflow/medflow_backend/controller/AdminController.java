package com.medflow.medflow_backend.controller;

import com.medflow.medflow_backend.dto.request.CreateDoctorRequest;
import com.medflow.medflow_backend.dto.request.CreateSpecialtyRequest;
import com.medflow.medflow_backend.dto.response.DoctorSummaryResponse;
import com.medflow.medflow_backend.dto.response.SpecialtyResponse;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import com.medflow.medflow_backend.service.specialty.SpecialtyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final SpecialtyService specialtyService;
    private final DoctorService doctorService;
    @PostMapping("/specialties")
    public ResponseEntity<SpecialtyResponse> createSpecialty(
            @Valid @RequestBody CreateSpecialtyRequest request
            ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(specialtyService.createSpecialty(request));
    }
    @PostMapping("/doctors")
    public ResponseEntity<DoctorSummaryResponse> createDoctor(
            @Valid @RequestBody CreateDoctorRequest request
    ) {
        DoctorSummaryResponse response = doctorService.createDoctor(
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PatchMapping("/doctors/{doctorId}/lock")
    public ResponseEntity<String> lockDoctor(@PathVariable Long doctorId) {
        doctorService.lockDoctor(doctorId);
        return ResponseEntity.noContent().build();
    }
}
