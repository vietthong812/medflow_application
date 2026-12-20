package com.medflow.medflow_backend.model;

import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.model.model_status.ScheduleStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

public class Schedule implements Identifiable<Long>{
    private Long id;
    private Long doctorId;
    private LocalDate workDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private ScheduleStatus status;
    private LocalDateTime heldUntil;
    private int version =0;

    public Schedule(Long id, Long doctorId, LocalDate workDate, LocalTime startTime, LocalTime endTime, ScheduleStatus status, LocalDateTime heldUntil, int version) {
        this.id = id;
        setDoctorId(doctorId);
        setWorkDate(workDate);
        setStartTime(startTime);
        setEndTime(endTime);
        setStatus(status);
        setHeldUntil(heldUntil);
        setVersion(version);
    }
    public Long getId() {
        return id;
    }
    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        if(validateDoctorId(doctorId)) {
            this.doctorId = doctorId;
        }
        else {
            throw new BusinessValidationException("Invalid doctor ID.");
        }
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        if(validateWorkDate(workDate)) {
            this.workDate = workDate;
        }
        else {
            throw new BusinessValidationException("Invalid work date.");
        }
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        if(validateStartTime(startTime)) {
            this.startTime = startTime;
        }
        else {
            throw new BusinessValidationException("Invalid start time.");
        }
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        if(validateEndTime(endTime)) {
            this.endTime = endTime;
        }
        else {
            throw new BusinessValidationException("Invalid end time.");
        }
    }

    public ScheduleStatus getStatus() {
        return status;
    }

    public void setStatus(ScheduleStatus status) {
        this.status = status;
    }

    public LocalDateTime getHeldUntil() {
        return heldUntil;
    }

    public void setHeldUntil(LocalDateTime heldUntil) {
        this.heldUntil = heldUntil;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public boolean validateDoctorId(Long doctorId) {
        return doctorId != null;
    }
    public boolean validateWorkDate(LocalDate workDate) {
        return workDate != null;
    }
    public boolean validateStartTime(LocalTime startTime) {
        return startTime != null;
    }
    public boolean validateEndTime(LocalTime endTime) {
        return startTime != null && endTime != null && endTime.isAfter(startTime);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Schedule schedule)) return false;
        return Objects.equals(id, schedule.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
