package com.fitness.exception;

public class FitnessException extends Exception {
    public FitnessException(String message) {
        super(message);
    }
    
    public FitnessException(String message, Throwable cause) {
        super(message, cause);
    }
}