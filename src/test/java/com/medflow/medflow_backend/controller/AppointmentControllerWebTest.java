package com.medflow.medflow_backend.controller;

import com.medflow.medflow_backend.dto.response.BookingResult;
import com.medflow.medflow_backend.exception.GlobalExceptionHandler;
import com.medflow.medflow_backend.exception.SlotUnavailableException;
import com.medflow.medflow_backend.service.appointment.AppointmentBookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppointmentController.class)
@Import(GlobalExceptionHandler.class)
class AppointmentControllerWebTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentBookingService bookingService;

    @Test
    void createsBookingWith201() throws Exception {
        when(bookingService.bookAppointment(any(), eq("idem-web-1")))
                .thenReturn(new BookingResult(null, true));

        mockMvc.perform(post("/api/appointments")
                        .header("Idempotency-Key", "idem-web-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patientId":30,"scheduleId":100,"reason":"Heart check"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.newlyCreated").value(true));

        verify(bookingService).bookAppointment(any(), eq("idem-web-1"));
    }

    @Test
    void idempotentReplayReturns200() throws Exception {
        when(bookingService.bookAppointment(any(), eq("idem-web-2")))
                .thenReturn(new BookingResult(null, false));

        mockMvc.perform(post("/api/appointments")
                        .header("Idempotency-Key", "idem-web-2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patientId":30,"scheduleId":100,"reason":"Heart check"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.newlyCreated").value(false));
    }

    @Test
    void missingIdempotencyHeaderReturns400BeforeServiceCall() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patientId":30,"scheduleId":100,"reason":"Heart check"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("MISSING_REQUEST_HEADER"));

        verify(bookingService, never()).bookAppointment(any(), any());
    }

    @Test
    void invalidReasonReturns400BeforeServiceCall() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .header("Idempotency-Key", "idem-short-reason")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patientId":30,"scheduleId":100,"reason":"bad"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        verify(bookingService, never()).bookAppointment(any(), any());
    }

    @Test
    void heldSlotReturns409AndErrorBody() throws Exception {
        when(bookingService.bookAppointment(any(), eq("idem-held-web")))
                .thenThrow(new SlotUnavailableException("Schedule slot is not available"));

        mockMvc.perform(post("/api/appointments")
                        .header("Idempotency-Key", "idem-held-web")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patientId":30,"scheduleId":100,"reason":"Heart check"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("SLOT_UNAVAILABLE"));
    }
}
