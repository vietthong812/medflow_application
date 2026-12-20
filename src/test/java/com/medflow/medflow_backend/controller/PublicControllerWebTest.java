package com.medflow.medflow_backend.controller;

import com.medflow.medflow_backend.dto.DoctorSearchCriteria;
import com.medflow.medflow_backend.dto.response.PageResponse;
import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.exception.GlobalExceptionHandler;
import com.medflow.medflow_backend.service.doctor.DoctorOverviewService;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import com.medflow.medflow_backend.service.schedule.ScheduleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PublicController.class)
@Import(GlobalExceptionHandler.class)
class PublicControllerWebTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private DoctorOverviewService doctorOverviewService;

    @MockitoBean
    private ScheduleService scheduleService;

    @Test
    void doctorsEndpointBindsFiltersAndPagination() throws Exception {
        when(doctorService.searchDoctors(any(DoctorSearchCriteria.class), eq(1), eq(5)))
                .thenReturn(new PageResponse<>(List.of(), 1, 5, 0, 0));

        mockMvc.perform(get("/api/public/doctors")
                        .queryParam("specialtyId", "10")
                        .queryParam("keyword", "heart")
                        .queryParam("maxFee", "500000")
                        .queryParam("sortBy", "fee_asc")
                        .queryParam("page", "1")
                        .queryParam("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.content").isArray());

        verify(doctorService).searchDoctors(any(DoctorSearchCriteria.class), eq(1), eq(5));
    }

    @Test
    void missingDoctorOverviewReturns404ErrorResponse() throws Exception {
        when(doctorOverviewService.getDoctorOverview(999L))
                .thenThrow(new EntityNotFoundException("Doctor with ID 999 not found."));

        mockMvc.perform(get("/api/public/doctors/999/overview"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Doctor with ID 999 not found."));
    }

    @Test
    void schedulesEndpointUsesRequestedWorkDate() throws Exception {
        LocalDate workDate = LocalDate.now().plusDays(1);
        when(scheduleService.getAvailableSchedules(eq(10L), eq(workDate))).thenReturn(List.of());

        mockMvc.perform(get("/api/public/doctors/10/schedules")
                        .queryParam("workDate", workDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(scheduleService).getAvailableSchedules(10L, workDate);
    }
}


