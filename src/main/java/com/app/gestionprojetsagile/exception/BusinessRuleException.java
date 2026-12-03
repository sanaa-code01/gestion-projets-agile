package com.app.gestionprojetsagile.exception;

/**
 * Thrown when a request is valid but breaks an Agile/business rule
 * (forbidden status transition, closed sprint, ...). Mapped to HTTP 409.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
