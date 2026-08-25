package com.sapphire.partner.model.domain;

/**
 * Enum representing the status of a service
 */
public enum ServiceStatus {
    DRAFT,      // Service created but not yet activated
    ACTIVE,     // Service is active and available
    REJECTED,   // Service was rejected during review
    SUSPENDED,  // Service is temporarily suspended
    INACTIVE    // Service is no longer active
}

// Made with Bob