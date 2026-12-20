package com.medflow.medflow_backend.model;

import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.model.model_status.UserStatus;

import java.util.Objects;

public class BaseUser implements Identifiable<Long> {
    protected Long id;
    protected String email;
    protected String fullName;
    protected UserStatus status;
    protected String phone;

    public BaseUser(Long id, String email, String fullName, UserStatus status, String phone) {
        this.id = id;
        setEmail(email);
        setFullName(fullName);
        setStatus(status);
        setPhone(phone);
    }


    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (validatePhone(phone)) {
            this.phone = phone.trim();
        }
        else {
            throw new BusinessValidationException("Invalid phone number format.");
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (validateEmail(email)) {
            this.email = email.toLowerCase().trim();
        }
        else {
            throw new BusinessValidationException("Invalid email format.");
        }
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if(validateFullName(fullName)) {
            this.fullName = fullName.trim();
        }
        else {
            throw new BusinessValidationException("Invalid full name.");
        }
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }
    private boolean validateFullName(String fullName) {
        return fullName != null && !fullName.isEmpty();
    }
    public boolean validateEmail(String email) {
        return email != null && !email.isEmpty() && email.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    }
    public boolean validatePhone(String phone) {
        return phone != null && !phone.isEmpty() && phone.matches("^\\d{10}$");
    }
    @Override
    public boolean equals(Object obj) {
        return obj instanceof BaseUser user && Objects.equals(id, user.id);
    }
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
