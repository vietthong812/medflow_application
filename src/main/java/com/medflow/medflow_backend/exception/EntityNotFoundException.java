package com.medflow.medflow_backend.exception;

public class EntityNotFoundException extends MedFlowException{
    public EntityNotFoundException(String message) {
        super("ENTITY_NOT_FOUND", message);
    }

}
