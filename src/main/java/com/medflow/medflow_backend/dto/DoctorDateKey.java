package com.medflow.medflow_backend.dto;

import java.time.LocalDate;

public record DoctorDateKey(Long doctorId, LocalDate workDate) {}
