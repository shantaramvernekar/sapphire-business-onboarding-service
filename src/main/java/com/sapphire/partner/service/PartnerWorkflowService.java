package com.sapphire.partner.service;

import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import com.sapphire.partner.dto.response.PartnerCreationResponse;
import com.sapphire.partner.dto.response.PartnerReviewResponse;
import com.sapphire.partner.dto.response.SignalResponse;
import com.sapphire.partner.dto.response.WorkflowStatusResponse;

/**
 * Service interface for partner workflow operations
 */
public interface PartnerWorkflowService {
    
    /**
     * Starts a new partner creation workflow
     * 
     * @param request The partner creation request
     * @return Response containing workflow ID and webhook URLs
     */
    PartnerCreationResponse startPartnerCreationWorkflow(CreatePartnerRequest request);
    
    /**
     * Sends an ACTIVATE signal to a running workflow
     * 
     * @param workflowId The workflow ID
     * @param request The activation request
     * @return Response indicating signal was sent
     */
    SignalResponse sendActivateSignal(String workflowId, ActivatePartnerRequest request);
    
    /**
     * Sends a REJECT signal to a running workflow
     * 
     * @param workflowId The workflow ID
     * @param request The rejection request
     * @return Response indicating signal was sent
     */
    SignalResponse sendRejectSignal(String workflowId, RejectPartnerRequest request);
    
    /**
     * Queries the status of a workflow
     *
     * @param workflowId The workflow ID
     * @return The current workflow status
     */
    WorkflowStatusResponse getWorkflowStatus(String workflowId);
    
    /**
     * Gets partner review webhook details
     *
     * @param partnerId The partner ID
     * @return Response containing webhook URLs for approval and rejection
     */
    PartnerReviewResponse getPartnerReview(String partnerId);
}

// Made with Bob
