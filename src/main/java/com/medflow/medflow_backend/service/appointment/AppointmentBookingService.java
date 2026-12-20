package com.medflow.medflow_backend.service.appointment;

import com.medflow.medflow_backend.config.MedFlowProperties;
import com.medflow.medflow_backend.dto.request.BookAppointmentRequest;
import com.medflow.medflow_backend.dto.response.AppointmentResponse;
import com.medflow.medflow_backend.dto.response.BookingResult;
import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.exception.SlotUnavailableException;
import com.medflow.medflow_backend.model.Appointment;
import com.medflow.medflow_backend.model.Doctor;
import com.medflow.medflow_backend.model.Patient;
import com.medflow.medflow_backend.model.Schedule;
import com.medflow.medflow_backend.model.model_status.AppointmentStatus;
import com.medflow.medflow_backend.model.model_status.ScheduleStatus;
import com.medflow.medflow_backend.repository.AppointmentRepository;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import com.medflow.medflow_backend.service.patient.PatientService;
import com.medflow.medflow_backend.service.schedule.ScheduleService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class AppointmentBookingService {
    private final AppointmentRepository appointmentRepository;
    private final PatientService patientService;
    private final ScheduleService scheduleService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final MedFlowProperties medFlowProperties;
    private final ReentrantLock[] lockStripes;
    public AppointmentBookingService(AppointmentRepository appointmentRepository, MedFlowProperties medFlowProperties,
                                     PatientService patientService, ScheduleService scheduleService,
                                     DoctorService doctorService, AppointmentService appointmentService) {
        this.appointmentRepository = appointmentRepository;
        this.patientService = patientService;
        this.scheduleService = scheduleService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.medFlowProperties = medFlowProperties;
        this.lockStripes = new ReentrantLock[medFlowProperties.booking().lockStripes()];
        for (int i = 0; i < lockStripes.length; i++) {
            lockStripes[i] = new ReentrantLock();
        }
    }



    public BookingResult bookAppointment(BookAppointmentRequest request, String idempotencyKey) {
        if(request==null){
            throw new BusinessValidationException("Invalid request: request cannot be null.");
        }
        if (idempotencyKey == null || idempotencyKey.isBlank()){
            throw new BusinessValidationException("Invalid request: idempotencyKey cannot be null or blank.");
        }
        Long patientId = request.patientId();
        Long scheduleId = request.scheduleId();
        String reason = request.reason();
        if(scheduleId == null || patientId == null){
            throw new BusinessValidationException("Invalid request: scheduleId and patientId are required.");
        }
        int index = Math.floorMod(scheduleId.hashCode(), lockStripes.length);
        ReentrantLock lock = lockStripes[index];
        lock.lock();
        try {
            // Do the booking logic here
            Patient patient = patientService.validateActivePatient(patientId);
            Appointment existingAppointment = appointmentRepository.findByPatientIdAndIdempotentKey(patientId, idempotencyKey);
            // Return the existing appointment if it exists
            if (existingAppointment != null) {
                Schedule existingSlot =
                        scheduleService.validateAndGetScheduleSlotById(existingAppointment.getScheduleId());
                Doctor doctor = doctorService.findDoctorByScheduleSlot(existingSlot);

                return new BookingResult(new AppointmentResponse(
                        existingAppointment.getAppointmentCode(),
                        patient.getFullName(),
                        doctor.getFullName(),
                        doctor.getSpecialty().getName(),
                        existingAppointment.getReason(),
                        existingAppointment.getStatus(),
                        existingSlot.getWorkDate(),
                        existingSlot.getStartTime(),
                        existingSlot.getEndTime(),
                        existingAppointment.getFeeAmount()
                ), false);
            }

            Schedule scheduleSlot = scheduleService.validateAndGetScheduleSlotById(scheduleId);
            if(scheduleSlot.getStatus() != ScheduleStatus.AVAILABLE) {
                throw new SlotUnavailableException("Schedule slot is not available");
            }
            LocalDate workDate = scheduleSlot.getWorkDate();
            LocalTime startTime = scheduleSlot.getStartTime();
            LocalTime endTime = scheduleSlot.getEndTime();
            LocalDateTime now = LocalDateTime.now();
            List<Appointment> activeAppointments = appointmentRepository.findActiveByPatientId(patientId);

            validateAppointment(activeAppointments, scheduleId, workDate, startTime, endTime, now);
            validateNumOfPendingAppointments(activeAppointments);

            Doctor doctor = doctorService.findDoctorByScheduleSlot(scheduleSlot);

            Appointment appointment = appointmentService.createAppointment(patientId, doctor, scheduleSlot, reason, idempotencyKey);

            scheduleService.updateScheduleSlot(scheduleSlot);
            return new BookingResult(new AppointmentResponse(
                    appointment.getAppointmentCode(),
                    patient.getFullName(),
                    doctor.getFullName(),
                    doctor.getSpecialty().getName(),
                    appointment.getReason(),
                    appointment.getStatus(),
                    scheduleSlot.getWorkDate(),
                    scheduleSlot.getStartTime(),
                    scheduleSlot.getEndTime(),
                    appointment.getFeeAmount()
            ), true);
        } finally {
            lock.unlock();
        }
    }
    private void validateAppointment(List<Appointment> activeAppointments, Long scheduleId, LocalDate workDate, LocalTime startTime, LocalTime endTime, LocalDateTime now) {
        for(Appointment existing: activeAppointments) {
            Schedule existingSlot = scheduleService.validateAndGetScheduleSlotById(existing.getScheduleId());
            if(existing.getScheduleId().equals(scheduleId)) {
                throw new BusinessValidationException("Patient already has an active appointment for this schedule slot.");
            }
            if(existingSlot.getWorkDate().equals(workDate) && existingSlot.getStartTime().isBefore(endTime) && startTime.isBefore(existingSlot.getEndTime())) {
                throw new BusinessValidationException("Patient already has an active appointment at the same date and time.");
            }
        }
        if (!LocalDateTime.of(workDate, startTime).isAfter(now.plusMinutes(medFlowProperties.booking().minAdvanceMinutes()))) {
            throw new BusinessValidationException("Appointments must be booked at least " + medFlowProperties.booking().minAdvanceMinutes() + " minutes in advance.");
        }
    }
    private void validateNumOfPendingAppointments(List<Appointment> activeAppointments){
        long pendingPaymentCount = activeAppointments.stream()
                .filter(appointment -> appointment.getStatus() == AppointmentStatus.PENDING_PAYMENT)
                .count();
        if (pendingPaymentCount >= medFlowProperties.booking().maxPendingAppointments()) {
            throw new BusinessValidationException("Patient already has the maximum number of pending-payment appointments.");
        }
    }

}
