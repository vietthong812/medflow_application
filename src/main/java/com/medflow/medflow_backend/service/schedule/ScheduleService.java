package com.medflow.medflow_backend.service.schedule;

import com.medflow.medflow_backend.config.MedFlowProperties;
import com.medflow.medflow_backend.dto.request.GenerateScheduleRequest;
import com.medflow.medflow_backend.dto.response.ScheduleSlotResponse;
import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.exception.DuplicateResourceException;
import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Doctor;
import com.medflow.medflow_backend.model.Schedule;
import com.medflow.medflow_backend.model.model_status.ScheduleStatus;
import com.medflow.medflow_backend.model.model_status.UserStatus;
import com.medflow.medflow_backend.repository.ScheduleRepository;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final DoctorService doctorService;
    private final MedFlowProperties medFlowProperties;
    private final AtomicLong idGenerator = new AtomicLong(0L);
    public ScheduleService(ScheduleRepository scheduleRepository, DoctorService doctorService,
                           MedFlowProperties medFlowProperties) {
        this.scheduleRepository = scheduleRepository;
        this.doctorService = doctorService;
        this.medFlowProperties = medFlowProperties;
    }

    public Schedule validateAndGetScheduleSlotById(Long scheduleSlotId) {
        return scheduleRepository.findById(scheduleSlotId).orElseThrow(() -> new EntityNotFoundException("Schedule slot with ID " + scheduleSlotId + " not found."));
    }

    public List<ScheduleSlotResponse> generateSchedules(GenerateScheduleRequest request) {
        Long doctorId = request.doctorId();
        Doctor doctor = doctorService.validateAndGetDoctorById(doctorId);
        if(doctor.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessValidationException("Doctor is not active.");
        }
        List<ScheduleSlotResponse> responses = new ArrayList<>();
        Long id = idGenerator.get(); // Generate a new ID for the schedule slot
        int slotMinutes = request.slotMinutes();
        LocalTime slotStartTime = request.shiftStart();
        LocalDate workDate = request.workDate();
        while(!slotStartTime.plusMinutes(slotMinutes).isAfter(request.shiftEnd())) {
            LocalTime slotEndTime = slotStartTime.plusMinutes(slotMinutes);
            LocalTime finalSlotStartTime = slotStartTime;
            if (scheduleRepository.findByDoctorIdAndWorkDate(doctorId, workDate).stream().anyMatch(slot -> slot.getStartTime().equals(finalSlotStartTime))) {
                throw new DuplicateResourceException("Schedule slot with start time " + slotStartTime +" already exists.");
            }
            slotStartTime=slotEndTime;
        }
        slotStartTime = request.shiftStart();
        while(!slotStartTime.plusMinutes(slotMinutes).isAfter(request.shiftEnd())) {
            // Logic to create and save schedule slots based on the request parameters
            // This is a placeholder for the actual implementation
            LocalTime slotEndTime = slotStartTime.plusMinutes(slotMinutes);
            scheduleRepository.save(new Schedule(id,doctorId, workDate, slotStartTime, slotEndTime, ScheduleStatus.AVAILABLE, null, 0));
            responses.add(new ScheduleSlotResponse(id, workDate, slotStartTime, slotEndTime, ScheduleStatus.AVAILABLE));
            slotStartTime=slotEndTime;
            id=idGenerator.incrementAndGet(); // Increment the ID for the next schedule slot
        }
        return responses;
    }
    public void blockSchedule(Long scheduleId, Long requestingDoctorId){
        Schedule slot = scheduleRepository.findById(scheduleId).orElseThrow(() -> new EntityNotFoundException("Schedule slot not found with ID: " + scheduleId));
        if(!slot.getDoctorId().equals(requestingDoctorId)) {
            throw new BusinessValidationException("Doctor does not have permission to block this schedule slot.");
        }
        if(slot.getStatus() != ScheduleStatus.AVAILABLE) {
            throw new BusinessValidationException("Only available slots can be blocked.");
        }
        slot.setStatus(ScheduleStatus.BLOCKED);
        slot.setVersion(slot.getVersion() + 1);
        scheduleRepository.save(slot);
    }
    public List<ScheduleSlotResponse> getAvailableSchedules(Long doctorId, LocalDate workDate){
        doctorService.validateAndGetDoctorById(doctorId);
        List<Schedule> slots = scheduleRepository.findByDoctorIdAndWorkDate(doctorId, workDate);
        return slots.stream()
                .filter(slot -> slot.getStatus() == ScheduleStatus.AVAILABLE)
                .filter(slot -> LocalDateTime.of(slot.getWorkDate(), slot.getStartTime()).isAfter(LocalDateTime.now().plusMinutes(medFlowProperties.booking().minAdvanceMinutes())))
                .sorted(Comparator.comparing(Schedule::getStartTime))
                .map(slot -> new ScheduleSlotResponse(slot.getId(), slot.getWorkDate(), slot.getStartTime(), slot.getEndTime(), slot.getStatus()))
                .collect(Collectors.toList());
    }

    public Map<LocalDate, List<ScheduleSlotResponse>> getWeeklyAvailableSlots(Long doctorId, LocalDate startDate, LocalDate endDate){
        doctorService.validateAndGetDoctorById(doctorId);
        if(startDate==null) startDate=LocalDate.now();
        if(endDate==null) endDate=startDate.plusDays(6);
        Map<LocalDate, List<ScheduleSlotResponse>> weeklySlots = new LinkedHashMap<>();
        LocalDate currentDate = startDate;
        while(!currentDate.isAfter(endDate)) {
            List<ScheduleSlotResponse> dailySlots = getAvailableSchedules(doctorId, currentDate);
            weeklySlots.put(currentDate, dailySlots);
            currentDate = currentDate.plusDays(1);
        }
        return weeklySlots;
    }

    public void updateScheduleSlot(Schedule scheduleSlot){
        scheduleSlot.setStatus(ScheduleStatus.HELD);
        scheduleSlot.setHeldUntil(LocalDateTime.now().plusMinutes(medFlowProperties.booking().holdMinutes()));
        scheduleSlot.setVersion(scheduleSlot.getVersion() + 1);
        scheduleRepository.save(scheduleSlot);
    }
}
