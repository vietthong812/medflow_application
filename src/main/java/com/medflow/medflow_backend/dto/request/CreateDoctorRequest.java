package com.medflow.medflow_backend.dto.request;

import com.medflow.medflow_backend.model.model_status.UserStatus;

import java.math.BigDecimal;

public record CreateDoctorRequest(
        Long id,
        String email,
        String fullName,
        String phone,
        Long specialtyId,
        String licenseNumber,
        String title,
        BigDecimal consultationFee,
        int yearsOfExperience,
        String roomNumber,
        UserStatus status
) {
}