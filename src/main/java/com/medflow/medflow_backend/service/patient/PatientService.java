package com.medflow.medflow_backend.service.patient;

import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.exception.DuplicateResourceException;
import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Patient;
import com.medflow.medflow_backend.model.model_status.UserStatus;
import com.medflow.medflow_backend.repository.PatientRepository;
import org.springframework.stereotype.Service;

@Service
public class PatientService {
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }
    public Patient validateAndGetPatientById(Long patientId) {
        return patientRepository.findById(patientId).orElseThrow(() -> new EntityNotFoundException("Patient with ID " + patientId + " not found."));
    }
    public void createPatient(Long patientId, String email, String fullName, String phone, UserStatus status){
        Patient patient = new Patient(patientId, email, fullName, status, phone);
        if(patientRepository.existsById(patient.getId())){
            throw new DuplicateResourceException("Patient with ID " + patient.getId() + " already exists.");
        }
        if(patientRepository.existsByEmail(email)){
            throw new DuplicateResourceException("Patient with email " + email + " already exists.");
        }
        patientRepository.save(patient);
    }
    public Patient validateActivePatient(Long patientId) {
        Patient patient = validateAndGetPatientById(patientId);
        if(patient.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessValidationException("Patient is not active");
        }
        return patient;
    }
}
