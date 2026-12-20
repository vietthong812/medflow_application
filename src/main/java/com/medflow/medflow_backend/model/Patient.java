package com.medflow.medflow_backend.model;

import com.medflow.medflow_backend.model.model_status.UserStatus;

public class Patient extends BaseUser{
    
    public Patient(Long id, String email, String fullName, UserStatus status, String phone) {
        super(id, email, fullName, status, phone);
    }
}
