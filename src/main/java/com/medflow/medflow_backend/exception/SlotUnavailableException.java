package com.medflow.medflow_backend.exception;

public class SlotUnavailableException extends MedFlowException{
    public SlotUnavailableException(String message) {
        super("SLOT_UNAVAILABLE",message);
    }
}
