package com.medflow.medflow_backend.dto.request;

import com.medflow.medflow_backend.exception.BusinessValidationException;

import java.time.LocalDate;
import java.time.LocalTime;

public record GenerateScheduleRequest(Long doctorId, LocalDate workDate, LocalTime shiftStart, LocalTime shiftEnd, int slotMinutes){
    public GenerateScheduleRequest {
        if(doctorId == null || doctorId <= 0) {
            throw new BusinessValidationException("Invalid doctor ID.");
        }
        if(workDate == null || workDate.isBefore(LocalDate.now()) || workDate.isAfter(LocalDate.now().plusDays(60))) {
            throw new BusinessValidationException("Invalid work date. It must be between today and 60 days from now.");
        }
        if(slotMinutes != 15 && slotMinutes != 30 && slotMinutes != 60) {
            throw new BusinessValidationException("Invalid slot minutes. It must be either 15, 30, or 60.");
        }
        if(shiftStart == null || shiftEnd == null || !shiftStart.isBefore(shiftEnd)) {
            throw new BusinessValidationException("Invalid shift times.");
        }
    }
}
