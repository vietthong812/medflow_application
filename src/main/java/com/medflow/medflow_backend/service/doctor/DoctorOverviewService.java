package com.medflow.medflow_backend.service.doctor;

import com.medflow.medflow_backend.dto.response.DoctorOverviewResponse;
import com.medflow.medflow_backend.dto.response.DoctorSummaryResponse;
import com.medflow.medflow_backend.dto.response.ScheduleSlotResponse;
import com.medflow.medflow_backend.model.Appointment;
import com.medflow.medflow_backend.model.Doctor;
import com.medflow.medflow_backend.service.appointment.AppointmentBookingService;
import com.medflow.medflow_backend.service.appointment.AppointmentService;
import com.medflow.medflow_backend.service.schedule.ScheduleService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

@Service
public class DoctorOverviewService {
    private final DoctorService doctorService;
    private final ScheduleService scheduleService;
    private final AppointmentService appointmentService;
    public DoctorOverviewService(DoctorService doctorService, ScheduleService scheduleService,
                                 AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.scheduleService = scheduleService;
        this.appointmentService = appointmentService;
    }
    public DoctorOverviewResponse getDoctorOverview(Long doctorId){
        Doctor doctor = doctorService.validateAndGetDoctorById(doctorId);
        try(var executor = Executors.newVirtualThreadPerTaskExecutor()){
            CompletableFuture<DoctorSummaryResponse> doctorFuture =
                    CompletableFuture.supplyAsync(() -> new DoctorSummaryResponse(doctor.getId(),
                            doctor.getFullName(),
                            doctor.getTitle(),
                            doctor.getSpecialty().getName(),
                            doctor.getConsultationFee(),
                            doctor.getYearsOfExperience(),
                            doctor.getRoomNumber()
                    ), executor);
            CompletableFuture<Map<LocalDate, List<ScheduleSlotResponse>>> weeklySlotsFuture =
                    CompletableFuture.supplyAsync(() -> scheduleService.getWeeklyAvailableSlots(doctorId, null, null), executor);
            CompletableFuture<Long> totalAppointmentsFuture =
                    CompletableFuture.supplyAsync(() -> (long) appointmentService.findActiveByDoctorIdOrStatusComplete(doctorId).size(), executor);
            CompletableFuture<Void> allFuture=
                    CompletableFuture.allOf(doctorFuture, weeklySlotsFuture, totalAppointmentsFuture);
            allFuture.join();
            DoctorSummaryResponse doctorSummary = doctorFuture.join();
            Map<LocalDate, List<ScheduleSlotResponse>> weeklySlots = weeklySlotsFuture.join();
            long totalAppointments = totalAppointmentsFuture.join();
            return new DoctorOverviewResponse(doctorSummary, weeklySlots, totalAppointments);
        }
    }
}
