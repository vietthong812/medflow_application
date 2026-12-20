package com.medflow.medflow_backend.controller;

import com.medflow.medflow_backend.dto.request.GenerateScheduleRequest;
import com.medflow.medflow_backend.dto.response.ScheduleSlotResponse;
import com.medflow.medflow_backend.dto.response.SpecialtyResponse;
import com.medflow.medflow_backend.exception.GlobalExceptionHandler;
import com.medflow.medflow_backend.model.model_status.ScheduleStatus;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import com.medflow.medflow_backend.service.schedule.ScheduleService;
import com.medflow.medflow_backend.service.specialty.SpecialtyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AdminController.class, DoctorScheduleController.class})
@Import(GlobalExceptionHandler.class)
class AdminAndScheduleControllerWebTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpecialtyService specialtyService;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private ScheduleService scheduleService;

    @Test
    void createsSpecialtyAndReturns201() throws Exception {
        when(specialtyService.createSpecialty(any()))
                .thenReturn(new SpecialtyResponse("CARD", "Cardiology", "Heart care", true));

        mockMvc.perform(post("/api/admin/specialties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":101,"code":"CARD","name":"Cardiology","description":"Heart care","active":true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CARD"))
                .andExpect(jsonPath("$.active").value(true));

        verify(specialtyService).createSpecialty(any());
    }

    @Test
    void generatesScheduleSlotsAndReturns201() throws Exception {
        LocalDate workDate = LocalDate.now().plusDays(2);
        when(scheduleService.generateSchedules(any(GenerateScheduleRequest.class)))
                .thenReturn(List.of(new ScheduleSlotResponse(100L, workDate, LocalTime.of(10, 0),
                        LocalTime.of(10, 30), ScheduleStatus.AVAILABLE)));

        mockMvc.perform(post("/api/doctor/schedules/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"doctorId":10,"workDate":"%s","shiftStart":"10:00:00","shiftEnd":"10:30:00","slotMinutes":30}
                                """.formatted(workDate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].scheduleId").value(100))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));

        verify(scheduleService).generateSchedules(any(GenerateScheduleRequest.class));
    }
}
