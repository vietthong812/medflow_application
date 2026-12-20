package com.medflow.medflow_backend.controller;

import com.medflow.medflow_backend.dto.request.GenerateScheduleRequest;
import com.medflow.medflow_backend.dto.response.ScheduleSlotResponse;
import com.medflow.medflow_backend.service.schedule.ScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor/schedules")
@RequiredArgsConstructor
public class DoctorScheduleController {
    private final ScheduleService scheduleService;
    @PostMapping("/generate")
    public ResponseEntity<List<ScheduleSlotResponse>> generateSchedules(@Valid @RequestBody GenerateScheduleRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(scheduleService.generateSchedules(request));
    }
    @PatchMapping("/{scheduleId}/block")
    public ResponseEntity<String> blockSchedule(
            @RequestParam("doctorId") Long requestingDoctorId,
            @PathVariable Long scheduleId) {
        scheduleService.blockSchedule(scheduleId, requestingDoctorId);
        return ResponseEntity.noContent().build();
    }
}
