package com.medflow.medflow_backend.dto.response;

public record BookingResult (AppointmentResponse appointment, boolean newlyCreated) {
}
