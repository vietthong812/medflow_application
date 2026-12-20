package com.medflow.medflow_backend.dto;

public record AppointmentIdempotencyKeyIndex(Long patientId, String idempotencyKey) {
}
