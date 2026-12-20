package com.medflow.medflow_backend.dto;

import java.math.BigDecimal;

public record DoctorRevenueSummary(int doctorId, BigDecimal revenue) {
}
