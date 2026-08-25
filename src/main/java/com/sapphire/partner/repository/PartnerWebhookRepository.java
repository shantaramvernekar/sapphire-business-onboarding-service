package com.sapphire.partner.repository;

import com.sapphire.partner.model.entity.PartnerWebhook;
import com.sapphire.partner.model.entity.PartnerWebhookId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for PartnerWebhook entity with composite key
 */
@Repository
public interface PartnerWebhookRepository extends JpaRepository<PartnerWebhook, PartnerWebhookId> {
    
    /**
     * Find webhook by workflow ID
     * 
     * @param workflowId The workflow ID
     * @return Optional containing the webhook if found
     */
    Optional<PartnerWebhook> findByWorkflowId(String workflowId);
    
    /**
     * Find all webhooks for a partner
     * 
     * @param partnerId The partner ID
     * @return List of webhooks for the partner
     */
    List<PartnerWebhook> findByPartnerId(String partnerId);
    
    /**
     * Check if a webhook exists for a workflow ID
     * 
     * @param workflowId The workflow ID
     * @return true if webhook exists, false otherwise
     */
    boolean existsByWorkflowId(String workflowId);
    
    /**
     * Check if a webhook exists for partner ID and workflow ID
     * 
     * @param partnerId The partner ID
     * @param workflowId The workflow ID
     * @return true if webhook exists, false otherwise
     */
    boolean existsByPartnerIdAndWorkflowId(String partnerId, String workflowId);
}

// Made with Bob
