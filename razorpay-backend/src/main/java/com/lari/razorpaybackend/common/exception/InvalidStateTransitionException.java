package com.lari.razorpaybackend.common.exception;

public class InvalidStateTransitionException extends RuntimeException {

    private final String fromState;
    private final String event;

    public InvalidStateTransitionException(String fromState, String event) {
        super(String.format("Invalid transition from state '%s' with event '%s'", fromState, event));
        this.fromState = fromState;
        this.event = event;
    }
}
