package com.sapphire.partner.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * JPA entity for partner_webhook table with composite primary key
 */
@Entity
@Table(name = "partner_webhook")
@IdClass(PartnerWebhookId.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerWebhook {
    
    @Id
    @Column(name = "partner_id", nullable = false)
    private String partnerId;
    
    @Id
    @Column(name = "workflow_id", nullable = false)
    private String workflowId;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

// Made with Bob
