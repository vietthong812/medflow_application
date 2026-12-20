package com.medflow.medflow_backend.repository;

import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Specialty;
import org.springframework.stereotype.Repository;

@Repository
public class SpecialtyRepository extends InMemoryRepository<Specialty, Long> {
    public SpecialtyRepository() {
        super();
    }
    public boolean existsByCode(String code) {
        return storage.values().stream().anyMatch(specialty->specialty.getCode().equals(code));
    }

}
