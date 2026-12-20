package com.medflow.medflow_backend.dto.response;

import java.math.BigDecimal;

public record DoctorSummaryResponse(Long id, String fullName, String title, String specialtyName, BigDecimal consultationFee, int yearsOfExperience, String roomNumber) {
}
