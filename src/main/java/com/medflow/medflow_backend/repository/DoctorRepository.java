package com.medflow.medflow_backend.repository;

import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Doctor;
import org.springframework.stereotype.Repository;

@Repository
public class DoctorRepository extends InMemoryRepository<Doctor, Long> {
    public DoctorRepository() {
        super();
    }
    public boolean existsByEmail(String email){
        return storage.values().stream().anyMatch(doctor -> doctor.getEmail().equals(email.trim().toLowerCase()));
    }
    public boolean existsByLicenseNumber(String licenseNumber){
        return storage.values().stream().anyMatch(doctor->doctor.getLicenseNumber().equals(licenseNumber.trim()));
    }

}
