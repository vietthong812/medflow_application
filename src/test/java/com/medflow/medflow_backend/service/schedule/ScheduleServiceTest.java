package com.medflow.medflow_backend.service.schedule;

import com.medflow.medflow_backend.config.MedFlowProperties;
import com.medflow.medflow_backend.dto.request.GenerateScheduleRequest;
import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.exception.DuplicateResourceException;
import com.medflow.medflow_backend.model.Doctor;
import com.medflow.medflow_backend.model.Schedule;
import com.medflow.medflow_backend.model.Specialty;
import com.medflow.medflow_backend.model.model_status.ScheduleStatus;
import com.medflow.medflow_backend.model.model_status.UserStatus;
import com.medflow.medflow_backend.repository.ScheduleRepository;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScheduleServiceTest {
    private ScheduleRepository repository;
    private ScheduleService scheduleService;
    private LocalDate workDate;

    @BeforeEach
    void setUp() {
        repository = new ScheduleRepository();
        DoctorService doctorService = mock(DoctorService.class);
        Doctor doctor = new Doctor(10L, "doctor@test.com", "Dr Test", "0900000001",
                new Specialty(1L, "CARD", "Cardiology", "Heart care", true), "LIC-10", "MD",
                new BigDecimal("250000"), 8, "R10", UserStatus.ACTIVE);
        when(doctorService.validateAndGetDoctorById(10L)).thenReturn(doctor);
        MedFlowProperties properties = new MedFlowProperties(
                new MedFlowProperties.Booking(10, 30, 2, 32),
                new MedFlowProperties.Cache(16));
        scheduleService = new ScheduleService(repository, doctorService, properties);
        workDate = LocalDate.now().plusDays(2);
    }

    @Test
    void generatesOnlyCompleteSlotsInRequestedShift() {
        var slots = scheduleService.generateSchedules(
                new GenerateScheduleRequest(10L, workDate, LocalTime.of(8, 0), LocalTime.of(9, 10), 30));

        assertEquals(2, slots.size());
        assertEquals(LocalTime.of(8, 0), slots.get(0).startTime());
        assertEquals(LocalTime.of(8, 30), slots.get(0).endTime());
        assertEquals(LocalTime.of(8, 30), slots.get(1).startTime());
        assertEquals(LocalTime.of(9, 0), slots.get(1).endTime());
        assertTrue(slots.stream().allMatch(slot -> slot.status() == ScheduleStatus.AVAILABLE));
        assertEquals(2, repository.findByDoctorIdAndWorkDate(10L, workDate).size());
    }

    @Test
    void rejectsDuplicateSlotStartTimeForDoctorAndDate() {
        scheduleService.generateSchedules(
                new GenerateScheduleRequest(10L, workDate, LocalTime.of(8, 0), LocalTime.of(9, 0), 30));

        assertThrows(DuplicateResourceException.class, () -> scheduleService.generateSchedules(
                new GenerateScheduleRequest(10L, workDate, LocalTime.of(8, 0), LocalTime.of(9, 0), 30)));
    }

    @Test
    void blockingAvailableSlotChangesStatusAndIncrementsVersion() {
        Schedule slot = new Schedule(50L, 10L, workDate, LocalTime.of(10, 0), LocalTime.of(10, 30),
                ScheduleStatus.AVAILABLE, null, 0);
        repository.save(slot);

        scheduleService.blockSchedule(50L, 10L);

        Schedule updated = repository.findById(50L).orElseThrow();
        assertEquals(ScheduleStatus.BLOCKED, updated.getStatus());
        assertEquals(1, updated.getVersion());
    }

    @Test
    void rejectsBlockingSlotOwnedByAnotherDoctor() {
        repository.save(new Schedule(51L, 10L, workDate, LocalTime.of(10, 0), LocalTime.of(10, 30),
                ScheduleStatus.AVAILABLE, null, 0));

        assertThrows(BusinessValidationException.class, () -> scheduleService.blockSchedule(51L, 99L));
        assertEquals(ScheduleStatus.AVAILABLE, repository.findById(51L).orElseThrow().getStatus());
    }

    @Test
    void availableSchedulesExcludeBlockedAndSortByStartTime() {
        repository.save(new Schedule(60L, 10L, workDate, LocalTime.of(11, 0), LocalTime.of(11, 30),
                ScheduleStatus.AVAILABLE, null, 0));
        repository.save(new Schedule(61L, 10L, workDate, LocalTime.of(10, 0), LocalTime.of(10, 30),
                ScheduleStatus.AVAILABLE, null, 0));
        repository.save(new Schedule(62L, 10L, workDate, LocalTime.of(9, 0), LocalTime.of(9, 30),
                ScheduleStatus.BLOCKED, null, 0));

        var available = scheduleService.getAvailableSchedules(10L, workDate);

        assertEquals(2, available.size());
        assertEquals(LocalTime.of(10, 0), available.get(0).startTime());
        assertEquals(LocalTime.of(11, 0), available.get(1).startTime());
    }
}

