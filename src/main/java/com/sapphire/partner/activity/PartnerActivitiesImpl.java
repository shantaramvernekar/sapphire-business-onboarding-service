package com.sapphire.partner.activity;

import com.sapphire.partner.client.PartnerServiceClient;
import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import com.sapphire.partner.model.entity.PartnerWebhook;
import com.sapphire.partner.repository.PartnerWebhookRepository;
import io.temporal.activity.Activity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Implementation of PartnerActivities
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PartnerActivitiesImpl implements PartnerActivities {
    
    private final PartnerServiceClient partnerServiceClient;
    private final PartnerWebhookRepository webhookRepository;
    
    @Override
    public String createPartnerInExternalSystem(CreatePartnerRequest request) {
        log.info("Activity: Creating partner in external system for user: {}", request.getUserId());
        
        try {
            // Call external partner service to create partner
            String partnerId = partnerServiceClient.createPartner(request);
            
            log.info("Activity: Partner created successfully with ID: {}", partnerId);
            return partnerId;
            
        } catch (Exception e) {
            log.error("Activity: Failed to create partner in external system", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public String createWebhookRecord(String partnerId, String workflowId) {
        log.info("Activity: Creating webhook record for partner: {}, workflow: {}", partnerId, workflowId);
        
        try {
            // Check if webhook already exists (idempotency)
            if (webhookRepository.existsByWorkflowId(workflowId)) {
                log.info("Activity: Webhook record already exists for workflow: {}", workflowId);
                return workflowId; // Return workflowId as identifier
            }
            
            // Create new webhook record with current timestamp
            LocalDateTime now = LocalDateTime.now();
            PartnerWebhook webhook = PartnerWebhook.builder()
                .partnerId(partnerId)
                .workflowId(workflowId)
                .updatedAt(now)
                .build();
            
            webhookRepository.save(webhook);
            
            log.info("Activity: Webhook record created for workflow: {}", workflowId);
            return workflowId;
            
        } catch (Exception e) {
            log.error("Activity: Failed to create webhook record", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public void activatePartner(String partnerId, ActivatePartnerRequest request) {
        log.info("Activity: Activating partner {}", partnerId);
        
        try {
            partnerServiceClient.activatePartner(partnerId, request);
            log.info("Activity: Partner {} activated successfully", partnerId);
            
        } catch (Exception e) {
            log.error("Activity: Failed to activate partner", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public void rejectPartner(String partnerId, RejectPartnerRequest request) {
        log.info("Activity: Rejecting partner {}", partnerId);
        
        try {
            partnerServiceClient.rejectPartner(partnerId, request);
            log.info("Activity: Partner {} rejected successfully", partnerId);
            
        } catch (Exception e) {
            log.error("Activity: Failed to reject partner", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public void updateWebhookStatus(String workflowId, String processedBy, String notes) {
        log.info("Activity: Updating webhook timestamp for workflow: {}", workflowId);
        
        try {
            PartnerWebhook webhook = webhookRepository.findByWorkflowId(workflowId)
                .orElseThrow(() -> new RuntimeException("Webhook not found for workflow: " + workflowId));
            
            // Update webhook timestamp
            webhook.setUpdatedAt(LocalDateTime.now());
            
            webhookRepository.save(webhook);
            
            log.info("Activity: Webhook timestamp updated successfully");
            
        } catch (Exception e) {
            log.error("Activity: Failed to update webhook timestamp", e);
            throw Activity.wrap(e);
        }
    }
}

// Made with Bob
