package com.medflow.medflow_backend.repository;

import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Patient;
import org.springframework.stereotype.Repository;

@Repository
public class PatientRepository extends InMemoryRepository<Patient, Long>{
    public PatientRepository() {
        super();
    }

    public boolean existsByEmail(String email) {
        return storage.values().stream().anyMatch(patient->patient.getEmail().equals(email.trim().toLowerCase()));
    }
}
