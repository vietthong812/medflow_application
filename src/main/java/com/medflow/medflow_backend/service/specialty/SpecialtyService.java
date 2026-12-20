package com.medflow.medflow_backend.service.specialty;

import com.medflow.medflow_backend.dto.request.CreateSpecialtyRequest;
import com.medflow.medflow_backend.dto.response.SpecialtyResponse;
import com.medflow.medflow_backend.exception.DuplicateResourceException;
import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Specialty;
import com.medflow.medflow_backend.repository.SpecialtyRepository;
import org.springframework.stereotype.Service;

@Service
public class SpecialtyService {
    private final SpecialtyRepository specialtyRepository;

    public SpecialtyService(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

    public Specialty validateAndGetSpecialtyById(Long specialtyId) {
        return specialtyRepository.findById(specialtyId).orElseThrow(() -> new EntityNotFoundException("Specialty with ID " + specialtyId + " not found."));
    }

    public SpecialtyResponse createSpecialty(CreateSpecialtyRequest request) {
        if (specialtyRepository.existsById(request.id())) {
            throw new DuplicateResourceException("Specialty with ID " + request.id() + " already exists.");
        }
        if(specialtyRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("Specialty with code " + request.code() + " already exists.");
        }
        Specialty specialty = new Specialty(request.id(), request.code(), request.name(), request.description(), request.active());
        specialtyRepository.save(specialty);
        return new SpecialtyResponse(specialty.getCode(), specialty.getName(), specialty.getDescription(), specialty.isActive());
    }
}
