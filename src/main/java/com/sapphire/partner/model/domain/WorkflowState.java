package com.sapphire.partner.model.domain;

/**
 * Enum representing the current state of the partner creation workflow
 */
public enum WorkflowState {
    /**
     * Workflow has been created
     */
    CREATED,
    
    /**
     * Partner has been created in external system
     */
    PARTNER_CREATED,
    
    /**
     * Webhook record has been created
     */
    WEBHOOK_CREATED,
    
    /**
     * Workflow is waiting for approval signal
     */
    AWAITING_APPROVAL,
    
    /**
     * Partner has been activated
     */
    ACTIVATED,
    
    /**
     * Partner has been rejected
     */
    REJECTED,
    
    /**
     * Workflow timed out waiting for signal
     */
    TIMED_OUT
}

// Made with Bob
