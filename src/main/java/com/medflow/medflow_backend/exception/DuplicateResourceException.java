package com.medflow.medflow_backend.exception;

public class DuplicateResourceException extends MedFlowException{
    public DuplicateResourceException(String message) {
        super("DUPLICATE_RESOURCE", message);
    }

}
