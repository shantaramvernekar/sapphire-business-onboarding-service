package com.sapphire.partner.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Composite key for ServiceWebhook entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceWebhookId implements Serializable {
    private String serviceId;
    private String workflowId;
}

// Made with Bob