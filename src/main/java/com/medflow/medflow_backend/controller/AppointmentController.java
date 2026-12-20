package com.medflow.medflow_backend.controller;

import com.medflow.medflow_backend.dto.request.BookAppointmentRequest;
import com.medflow.medflow_backend.dto.response.BookingResult;
import com.medflow.medflow_backend.service.appointment.AppointmentBookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentBookingService appointmentBookingService;

    @PostMapping()
    public ResponseEntity<BookingResult> bookAppointment(
            @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey,
            @Valid @RequestBody BookAppointmentRequest request) {
        BookingResult bookingResult = appointmentBookingService.bookAppointment(request, idempotencyKey);
        if (bookingResult.newlyCreated()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(bookingResult);
        }
        return ResponseEntity.ok(bookingResult);
    }
}
