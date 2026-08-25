package com.sapphire.partner.workflow;

import com.sapphire.partner.activity.PartnerActivities;
import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import com.sapphire.partner.model.domain.PartnerStatus;
import com.sapphire.partner.model.domain.WorkflowState;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;

/**
 * Implementation of the partner creation workflow
 */
public class PartnerCreationWorkflowImpl implements PartnerCreationWorkflow {
    
    private static final Logger logger = Workflow.getLogger(PartnerCreationWorkflowImpl.class);
    
    // Workflow state
    private WorkflowState currentState = WorkflowState.CREATED;
    private String partnerId;
    private boolean activated = false;
    private boolean rejected = false;
    private boolean setupComplete = false;
    private ActivatePartnerRequest activateRequest;
    private RejectPartnerRequest rejectRequest;
    
    // Activity stub with retry configuration
    private final PartnerActivities activities = Workflow.newActivityStub(
        PartnerActivities.class,
        ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofSeconds(30))
            .setRetryOptions(RetryOptions.newBuilder()
                .setInitialInterval(Duration.ofSeconds(1))
                .setMaximumInterval(Duration.ofSeconds(10))
                .setBackoffCoefficient(2.0)
                .setMaximumAttempts(3)
                .build())
            .build()
    );
    
    @Override
    public PartnerCreationResult createPartner(CreatePartnerRequest request) {
        logger.info("Starting partner creation workflow for user: {}", request.getUserId());
        
        try {
            // Step 1: Create partner in external system with DRAFT status
            logger.info("Step 1: Creating partner in external system");
            partnerId = activities.createPartnerInExternalSystem(request);
            currentState = WorkflowState.PARTNER_CREATED;
            logger.info("Partner created with ID: {}", partnerId);
            
            // Step 2: Create webhook record in database
            logger.info("Step 2: Creating webhook record");
            String workflowId = Workflow.getInfo().getWorkflowId();
            activities.createWebhookRecord(partnerId, workflowId);
            currentState = WorkflowState.WEBHOOK_CREATED;
            logger.info("Webhook record created for workflow: {}", workflowId);
            
            // Mark setup as complete - this allows the API to return
            setupComplete = true;
            logger.info("Initial setup complete, partner ID: {}", partnerId);
            
            // Step 3: Wait for signal with 7-day timeout
            logger.info("Step 3: Waiting for approval signal (timeout: 7 days)");
            currentState = WorkflowState.AWAITING_APPROVAL;
            
            boolean signalReceived = Workflow.await(
                Duration.ofDays(7),
                () -> activated || rejected
            );
            
            // Step 4: Process based on signal received
            if (activated) {
                logger.info("ACTIVATE signal received, updating partner status");
                currentState = WorkflowState.ACTIVATED;
                
                // Activate partner
                activities.activatePartner(partnerId, activateRequest);
                
                // Update webhook record
                activities.updateWebhookStatus(
                    workflowId,
                    activateRequest != null ? activateRequest.getUserId() : null,
                    activateRequest != null ? activateRequest.getNotes() : null
                );
                
                logger.info("Partner {} activated successfully", partnerId);
                return PartnerCreationResult.builder()
                    .partnerId(partnerId)
                    .status(PartnerStatus.ACTIVE)
                    .message("Partner activated successfully")
                    .build();
                    
            } else if (rejected) {
                logger.info("REJECT signal received, updating partner status");
                currentState = WorkflowState.REJECTED;
                
                // Reject partner
                activities.rejectPartner(partnerId, rejectRequest);
                
                // Update webhook record
                activities.updateWebhookStatus(
                    workflowId,
                    rejectRequest != null ? rejectRequest.getUserId() : null,
                    rejectRequest != null ? rejectRequest.getReason() : null
                );
                
                logger.info("Partner {} rejected", partnerId);
                return PartnerCreationResult.builder()
                    .partnerId(partnerId)
                    .status(PartnerStatus.REJECTED)
                    .message("Partner rejected: " + (rejectRequest != null ? rejectRequest.getReason() : "No reason provided"))
                    .build();
                    
            } else {
                // Timeout occurred
                logger.warn("Workflow timed out waiting for signal");
                currentState = WorkflowState.TIMED_OUT;
                
                return PartnerCreationResult.builder()
                    .partnerId(partnerId)
                    .status(PartnerStatus.DRAFT)
                    .message("Workflow timed out - partner remains in DRAFT status")
                    .build();
            }
            
        } catch (Exception e) {
            logger.error("Error in partner creation workflow", e);
            throw e;
        }
    }
    
    @Override
    public void activatePartner(ActivatePartnerRequest request) {
        logger.info("Received ACTIVATE signal from user: {}", request.getUserId());
        
        // Only activate if not already rejected
        if (!rejected) {
            this.activateRequest = request;
            this.activated = true;
            logger.info("Partner activation signal accepted");
        } else {
            logger.warn("Cannot activate - partner already rejected");
        }
    }
    
    @Override
    public void rejectPartner(RejectPartnerRequest request) {
        logger.info("Received REJECT signal from user: {}", request.getUserId());
        
        // Only reject if not already activated
        if (!activated) {
            this.rejectRequest = request;
            this.rejected = true;
            logger.info("Partner rejection signal accepted");
        } else {
            logger.warn("Cannot reject - partner already activated");
        }
    }
    
    @Override
    public WorkflowState getWorkflowState() {
        return currentState;
    }
    
    @Override
    public String getPartnerId() {
        return partnerId;
    }
    
    @Override
    public boolean isSetupComplete() {
        return setupComplete;
    }
}

// Made with Bob
