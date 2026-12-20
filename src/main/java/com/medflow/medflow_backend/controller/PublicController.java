package com.medflow.medflow_backend.controller;

import com.medflow.medflow_backend.dto.DoctorSearchCriteria;
import com.medflow.medflow_backend.dto.response.DoctorOverviewResponse;
import com.medflow.medflow_backend.dto.response.DoctorSummaryResponse;
import com.medflow.medflow_backend.dto.response.PageResponse;
import com.medflow.medflow_backend.dto.response.ScheduleSlotResponse;
import com.medflow.medflow_backend.service.doctor.DoctorOverviewService;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import com.medflow.medflow_backend.service.schedule.ScheduleService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final DoctorService doctorService;
    private final DoctorOverviewService doctorOverviewService;
    private final ScheduleService scheduleService;
    @GetMapping("/doctors")
    public ResponseEntity<PageResponse<DoctorSummaryResponse>> getDoctors(
            @RequestParam(required = false) Long specialtyId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal maxFee,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size
    ) {
        DoctorSearchCriteria criteria = new DoctorSearchCriteria(specialtyId, keyword, maxFee, sortBy);
        PageResponse<DoctorSummaryResponse> pageResponse = doctorService.searchDoctors(criteria, page, size);
        return ResponseEntity.ok(pageResponse);
    }

    @GetMapping("/doctors/{doctorId}/overview")
    public ResponseEntity<DoctorOverviewResponse> getDoctorOverview(@PathVariable Long doctorId) {
        return ResponseEntity.ok(doctorOverviewService.getDoctorOverview(doctorId));
    }

    @GetMapping("/doctors/{doctorId}/schedules")
    public ResponseEntity<List<ScheduleSlotResponse>> getDoctorSchedules(
            @PathVariable Long doctorId,
            @RequestParam(required = false) LocalDate workDate)
    {
        if (workDate == null) {
            workDate = LocalDate.now();
        }
        return ResponseEntity.ok(scheduleService.getAvailableSchedules(doctorId, workDate));
    }
}
