package com.medflow.medflow_backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record  RevenueReportSummary (BigDecimal totalRevenue,
                                     Map<String, BigDecimal> revenueBySpecialty,
                                     List<DoctorRevenueSummary> top3Doctors) {
}
