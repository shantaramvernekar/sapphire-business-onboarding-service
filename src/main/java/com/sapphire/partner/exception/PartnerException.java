package com.sapphire.partner.exception;

/**
 * Exception thrown for partner-related errors
 */
public class PartnerException extends RuntimeException {
    
    public PartnerException(String message) {
        super(message);
    }
    
    public PartnerException(String message, Throwable cause) {
        super(message, cause);
    }
}

// Made with Bob
