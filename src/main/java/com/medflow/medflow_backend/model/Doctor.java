package com.medflow.medflow_backend.model;

import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.model.model_status.UserStatus;

import java.math.BigDecimal;
import java.util.Objects;

public class Doctor extends BaseUser{
    private Specialty specialty;
    private String licenseNumber;
    private String title;
    private BigDecimal consultationFee;
    private int yearsOfExperience;
    private String roomNumber;

    public Doctor(Long id, String email, String fullName, String phone, Specialty specialty, String licenseNumber, String title, BigDecimal consultationFee, int yearsOfExperience, String roomNumber, UserStatus status) {
        super(id, email, fullName, status, phone);
        setSpecialty(specialty);
        setLicenseNumber(licenseNumber);
        setTitle(title);
        setConsultationFee(consultationFee);
        setYearsOfExperience(yearsOfExperience);
        setRoomNumber(roomNumber);
    }

    public Specialty getSpecialty() {
        return specialty;
    }

    public void setSpecialty(Specialty specialty) {
        if (specialty != null && specialty.isActive()) {
            this.specialty = specialty;
        } else {
            throw new BusinessValidationException("Specialty must be active and not null.");
        }
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        if (validateLicenseNumber(licenseNumber)) {
            this.licenseNumber = licenseNumber.trim();
        }
        else {
            throw new BusinessValidationException("Invalid license number format.");
        }
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (validateTitle(title)) {
            this.title = title.trim();
        }
        else {
            throw new BusinessValidationException("Invalid title.");
        }
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        if (validateConsultationFee(consultationFee)) {
            this.consultationFee = consultationFee;
        }
        else {
            throw new BusinessValidationException("Consultation fee must be greater than 0.");
        }
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        if (validateYearsOfExperience(yearsOfExperience)) {
            this.yearsOfExperience = yearsOfExperience;
        }
        else {
            throw new BusinessValidationException("Years of experience must be non-negative.");
        }
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        if (validateRoomNumber(roomNumber)) {
            this.roomNumber = roomNumber.trim();
        }
        else {
            throw new BusinessValidationException("Invalid room number format.");
        }
    }
    private boolean validateTitle(String title) {
        return title != null && !title.isEmpty();
    }

    public boolean validateLicenseNumber(String licenseNumber) {
        return licenseNumber != null && !licenseNumber.isEmpty();
    }
    public boolean validateRoomNumber(String roomNumber) {
        return roomNumber != null && !roomNumber.isEmpty();
    }
    public boolean validateConsultationFee(BigDecimal consultationFee) {
        return consultationFee != null && consultationFee.compareTo(BigDecimal.ZERO) > 0;
    }
    public boolean validateYearsOfExperience(int yearsOfExperience) {
        return yearsOfExperience >= 0;
    }
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Doctor doctor)) return false;
        return Objects.equals(id, doctor.id);
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", phone='" + phone + '\'' +
                ", specialty=" + specialty +
                ", licenseNumber='" + licenseNumber + '\'' +
                ", title='" + title + '\'' +
                ", consultationFee=" + consultationFee +
                ", yearsOfExperience=" + yearsOfExperience +
                ", roomNumber='" + roomNumber + '\'' +
                ", status=" + status +
                '}';
    }
}
