package com.sapphire.partner.workflow;

import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import com.sapphire.partner.model.domain.WorkflowState;
import io.temporal.workflow.QueryMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 * Temporal workflow interface for partner creation and lifecycle management
 */
@WorkflowInterface
public interface PartnerCreationWorkflow {
    
    /**
     * Main workflow method that orchestrates partner creation
     * 
     * @param request The partner creation request
     * @return PartnerCreationResult containing partner ID and workflow status
     */
    @WorkflowMethod
    PartnerCreationResult createPartner(CreatePartnerRequest request);
    
    /**
     * Signal method to activate a partner
     * 
     * @param request The activation request with user ID and notes
     */
    @SignalMethod
    void activatePartner(ActivatePartnerRequest request);
    
    /**
     * Signal method to reject a partner
     * 
     * @param request The rejection request with user ID and reason
     */
    @SignalMethod
    void rejectPartner(RejectPartnerRequest request);
    
    /**
     * Query method to get the current workflow state
     * 
     * @return The current workflow state
     */
    @QueryMethod
    WorkflowState getWorkflowState();
    
    /**
     * Query method to get the partner ID
     *
     * @return The partner ID
     */
    @QueryMethod
    String getPartnerId();
    
    /**
     * Query method to check if initial setup is complete
     * Returns true after partner creation and webhook record are created
     *
     * @return true if partner and webhook are created
     */
    @QueryMethod
    boolean isSetupComplete();
}

// Made with Bob
