package com.sapphire.partner.workflow;

import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;
import com.sapphire.partner.model.domain.WorkflowState;
import io.temporal.workflow.QueryMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 * Temporal workflow interface for service creation and lifecycle management
 */
@WorkflowInterface
public interface ServiceCreationWorkflow {
    
    /**
     * Main workflow method that orchestrates service creation
     * 
     * @param request The service creation request
     * @return ServiceCreationResult containing service ID and workflow status
     */
    @WorkflowMethod
    ServiceCreationResult createService(CreateServiceRequest request);
    
    /**
     * Signal method to activate a service
     * 
     * @param request The activation request with user ID and notes
     */
    @SignalMethod
    void activateService(ActivateServiceRequest request);
    
    /**
     * Signal method to reject a service
     * 
     * @param request The rejection request with user ID and notes
     */
    @SignalMethod
    void rejectService(RejectServiceRequest request);
    
    /**
     * Query method to get the current workflow state
     * 
     * @return The current workflow state
     */
    @QueryMethod
    WorkflowState getWorkflowState();
    
    /**
     * Query method to get the service ID
     *
     * @return The service ID
     */
    @QueryMethod
    String getServiceId();
    
    /**
     * Query method to check if initial setup is complete
     * Returns true after service creation and webhook record are created
     *
     * @return true if service and webhook are created
     */
    @QueryMethod
    boolean isSetupComplete();
}

// Made with Bob