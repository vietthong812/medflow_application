package com.medflow.medflow_backend.dto.response;

import com.medflow.medflow_backend.model.model_status.ScheduleStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleSlotResponse (Long scheduleId, LocalDate workDate, LocalTime startTime, LocalTime endTime, ScheduleStatus status) {
}
