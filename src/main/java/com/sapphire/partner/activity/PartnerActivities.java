package com.sapphire.partner.activity;

import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

/**
 * Activity interface for partner-related operations
 */
@ActivityInterface
public interface PartnerActivities {
    
    /**
     * Creates a partner in the external partner service
     * 
     * @param request The partner creation request
     * @return The ID of the created partner
     */
    @ActivityMethod
    String createPartnerInExternalSystem(CreatePartnerRequest request);
    
    /**
     * Creates a webhook record in the database
     * 
     * @param partnerId The partner ID
     * @param workflowId The workflow ID
     * @return The created webhook record ID
     */
    @ActivityMethod
    String createWebhookRecord(String partnerId, String workflowId);
    
    /**
     * Activates a partner in the external system
     *
     * @param partnerId The partner ID
     * @param request The activation request
     */
    @ActivityMethod
    void activatePartner(String partnerId, ActivatePartnerRequest request);
    
    /**
     * Rejects a partner in the external system
     *
     * @param partnerId The partner ID
     * @param request The rejection request
     */
    @ActivityMethod
    void rejectPartner(String partnerId, RejectPartnerRequest request);
    
    /**
     * Updates the webhook record timestamp in the database
     *
     * @param workflowId The workflow ID
     * @param processedBy The user who processed the webhook
     * @param notes Additional notes
     */
    @ActivityMethod
    void updateWebhookStatus(String workflowId, String processedBy, String notes);
}

// Made with Bob
