package com.medflow.medflow_backend.model;

import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.model.model_status.AppointmentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment implements Identifiable<Long> {
    private Long id;
    private String appointmentCode;
    private Long patientId;
    private Long doctorId;
    private Long scheduleId;
    private BigDecimal feeAmount;
    private String reason;
    private AppointmentStatus status = AppointmentStatus.PENDING_PAYMENT;
    private String cancelReason = null;
    private String idempotencyKey;
    private int version = 0;
    private LocalDateTime checkedInAt = null;

    public Appointment(Long id, String appointmentCode, Long patientId, Long doctorId, Long scheduleId, BigDecimal feeAmount, String reason, String idempotencyKey) {
        this.id = id;
        setAppointmentCode(appointmentCode);
        setPatientId(patientId);
        setDoctorId(doctorId);
        setScheduleId(scheduleId);
        setFeeAmount(feeAmount);
        setReason(reason);
        setIdempotencyKey(idempotencyKey);
    }
    public Long getId() {
        return id;
    }

    public String getAppointmentCode() {
        return appointmentCode;
    }

    public void setAppointmentCode(String appointmentCode) {
        if(validateAppointmentCode(appointmentCode)) {
            this.appointmentCode = appointmentCode;
        }
        else {
            throw new BusinessValidationException("Invalid appointment code.");
        }
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        if(validatePatientId(patientId)) {
            this.patientId = patientId;
        }
        else {
            throw new BusinessValidationException("Invalid patient ID.");
        }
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

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        if(validateScheduleId(scheduleId)) {
            this.scheduleId = scheduleId;
        }
        else {
            throw new BusinessValidationException("Invalid schedule ID.");
        }
    }

    public BigDecimal getFeeAmount() {
        return feeAmount;
    }

    public void setFeeAmount(BigDecimal feeAmount) {
        if(validateFeeAmount(feeAmount)) {
            this.feeAmount = feeAmount;
        }
        else {
            throw new BusinessValidationException("Invalid fee amount.");
        }
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        if(validateReason(reason)) {
            this.reason = reason;
        }
        else {
            throw new BusinessValidationException("Invalid reason.");
        }
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        if(validateStatus(status)) {
            this.status = status;
        }
        else {
            throw new BusinessValidationException("Invalid appointment status.");
        }
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        if(validateIdempotencyKey(idempotencyKey)) {
            this.idempotencyKey = idempotencyKey;
        }
        else {
            throw new BusinessValidationException("Invalid idempotency key.");
        }
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        if(validateVersion(version)) {
            this.version = version;
        }
        else {
            throw new BusinessValidationException("Invalid version number.");
        }
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(LocalDateTime checkedInAt) {
        this.checkedInAt = checkedInAt;
    }

    //validation methods
    public boolean isActive() {
        return this.status != AppointmentStatus.CANCELLED && this.status != AppointmentStatus.EXPIRED && this.status != AppointmentStatus.COMPLETED;
    }
    public boolean validateAppointmentCode(String appointmentCode) {
        return appointmentCode != null && !appointmentCode.trim().isBlank();
    }

    public boolean validatePatientId(Long patientId) {
        return patientId != null;
    }

    public boolean validateDoctorId(Long doctorId) {
        return doctorId != null;
    }

    public boolean validateScheduleId(Long scheduleId) {
        return scheduleId != null;
    }

    public boolean validateFeeAmount(BigDecimal feeAmount) {
        return feeAmount != null && feeAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean validateReason(String reason) {
        reason = reason != null ? reason.trim() : "";
        return !reason.isBlank() && reason.length() <= 500 && reason.length() >= 5;
    }

    public boolean validateStatus(AppointmentStatus status) {
        return status != null;
    }

    public boolean validateIdempotencyKey(String idempotencyKey) {
        return idempotencyKey != null && !idempotencyKey.trim().isBlank();
    }

    public boolean validateVersion(int version) {
        return version >= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Appointment that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
