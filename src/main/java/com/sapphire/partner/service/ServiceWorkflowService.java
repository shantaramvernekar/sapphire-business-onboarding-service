package com.sapphire.partner.service;

import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;
import com.sapphire.partner.dto.response.ServiceCreationResponse;
import com.sapphire.partner.dto.response.ServiceReviewResponse;
import com.sapphire.partner.dto.response.SignalResponse;
import com.sapphire.partner.dto.response.WorkflowStatusResponse;

/**
 * Service interface for managing service workflows
 */
public interface ServiceWorkflowService {
    
    /**
     * Starts a new service creation workflow
     * 
     * @param request The service creation request
     * @return ServiceCreationResponse with workflow details
     */
    ServiceCreationResponse startServiceCreationWorkflow(CreateServiceRequest request);
    
    /**
     * Sends an activate signal to a running workflow
     * 
     * @param workflowId The workflow ID
     * @param request The activation request
     * @return SignalResponse with status
     */
    SignalResponse sendActivateSignal(String workflowId, ActivateServiceRequest request);
    
    /**
     * Sends a reject signal to a running workflow
     * 
     * @param workflowId The workflow ID
     * @param request The rejection request
     * @return SignalResponse with status
     */
    SignalResponse sendRejectSignal(String workflowId, RejectServiceRequest request);
    
    /**
     * Gets the current status of a workflow
     *
     * @param workflowId The workflow ID
     * @return WorkflowStatusResponse with current state
     */
    WorkflowStatusResponse getWorkflowStatus(String workflowId);
    
    /**
     * Gets service review webhook details
     *
     * @param serviceId The service ID
     * @return ServiceReviewResponse with webhook URLs for approval and rejection
     */
    ServiceReviewResponse getServiceReview(String serviceId);
}

// Made with Bob