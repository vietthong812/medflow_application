package com.medflow.medflow_backend.dto.request;

public record CreateSpecialtyRequest(
        Long id,
        String code,
        String name,
        String description,
        boolean active) {
}
