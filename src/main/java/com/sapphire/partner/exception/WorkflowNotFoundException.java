package com.sapphire.partner.exception;

/**
 * Exception thrown when a workflow is not found
 */
public class WorkflowNotFoundException extends RuntimeException {
    
    public WorkflowNotFoundException(String message) {
        super(message);
    }
    
    public WorkflowNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

// Made with Bob
