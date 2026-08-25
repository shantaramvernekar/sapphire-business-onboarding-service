package com.sapphire.partner.repository;

import com.sapphire.partner.model.entity.ServiceWebhook;
import com.sapphire.partner.model.entity.ServiceWebhookId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for ServiceWebhook entity
 */
@Repository
public interface ServiceWebhookRepository extends JpaRepository<ServiceWebhook, ServiceWebhookId> {
    
    /**
     * Find webhook by workflow ID
     */
    Optional<ServiceWebhook> findByWorkflowId(String workflowId);
    
    /**
     * Find all webhooks for a service
     */
    List<ServiceWebhook> findByServiceId(String serviceId);
    
    /**
     * Check if webhook exists for workflow ID
     */
    boolean existsByWorkflowId(String workflowId);
}

// Made with Bob