package com.medflow.medflow_backend.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "medflow")
@Validated
public record MedFlowProperties(@Valid Booking booking, @Valid Cache cache) {

    public record Booking(
            @Min(1)
            int holdMinutes,

            @Min(0)
            int minAdvanceMinutes,

            @Min(1)
            int maxPendingAppointments,

            @Min(1)
            int lockStripes

    ) {}

    public record Cache(

            @Min(1)
            int doctorCapacity

    ) {}
}
