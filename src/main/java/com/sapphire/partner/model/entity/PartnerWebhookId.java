package com.sapphire.partner.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite primary key for PartnerWebhook entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerWebhookId implements Serializable {
    
    private String partnerId;
    private String workflowId;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PartnerWebhookId that = (PartnerWebhookId) o;
        return Objects.equals(partnerId, that.partnerId) && 
               Objects.equals(workflowId, that.workflowId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(partnerId, workflowId);
    }
}

// Made with Bob
