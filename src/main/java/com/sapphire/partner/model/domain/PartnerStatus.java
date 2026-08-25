package com.sapphire.partner.model.domain;

/**
 * Enum representing the status of a partner in the onboarding lifecycle
 */
public enum PartnerStatus {
    /**
     * Partner has been created but not yet approved
     */
    DRAFT,
    
    /**
     * Partner has been approved and is active
     */
    ACTIVE,
    
    /**
     * Partner has been rejected
     */
    REJECTED
}

// Made with Bob
