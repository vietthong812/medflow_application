package com.medflow.medflow_backend.dto;

import com.medflow.medflow_backend.exception.BusinessValidationException;

import java.math.BigDecimal;

public record DoctorSearchCriteria (Long specialtyId, String keyword, BigDecimal maxFee, String sortBy) {
    public DoctorSearchCriteria{
        keyword = (keyword == null) ? null : keyword.trim();
        if(maxFee != null && maxFee.compareTo(BigDecimal.ZERO) <= 0){
            throw new BusinessValidationException("maxFee cannot be negative or zero.");
        }
    }
}
