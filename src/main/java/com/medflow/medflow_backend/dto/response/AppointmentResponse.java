package com.medflow.medflow_backend.dto.response;


import com.medflow.medflow_backend.model.model_status.AppointmentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

//time: startTime - endTime from schedule
//date: workDate from schedule
//specialty: specialty from doctor
public record AppointmentResponse(
        String appointmentCode, String patientName,
        String doctorName, String specialty,
        String reason, AppointmentStatus status,
        LocalDate date, LocalTime startTime, LocalTime endTime,
        BigDecimal feeAmount) {
}
