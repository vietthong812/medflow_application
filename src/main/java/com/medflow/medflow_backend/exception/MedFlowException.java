package com.medflow.medflow_backend.exception;

public abstract class MedFlowException extends RuntimeException {
    private final String errorCode;
    protected MedFlowException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    public String getErrorCode() { return errorCode; }
}
