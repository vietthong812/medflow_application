package com.medflow.medflow_backend.exception;

public class BusinessValidationException extends MedFlowException{
    public BusinessValidationException(String message) {
        super("BUSINESS_VALIDATION_ERROR", message);
    }
}
