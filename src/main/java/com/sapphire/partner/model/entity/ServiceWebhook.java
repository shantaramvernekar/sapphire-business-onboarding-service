package com.sapphire.partner.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a service webhook record
 */
@Entity
@Table(name = "service_webhook")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(ServiceWebhookId.class)
public class ServiceWebhook {
    
    @Id
    @Column(name = "service_id", nullable = false)
    private String serviceId;
    
    @Id
    @Column(name = "workflow_id", nullable = false)
    private String workflowId;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

// Made with Bob