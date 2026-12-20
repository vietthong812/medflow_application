package com.medflow.medflow_backend.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record DoctorOverviewResponse(DoctorSummaryResponse doctor, Map<LocalDate, List<ScheduleSlotResponse>> weeklySlots, long totalActiveAppointments) {
}
