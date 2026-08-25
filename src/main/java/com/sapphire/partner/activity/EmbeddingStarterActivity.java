package com.sapphire.partner.activity;

import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;
import com.sapphire.partner.model.EmbeddingRequest;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

/**
 * Activity interface for service-related operations
 */
@ActivityInterface
public interface EmbeddingStarterActivity {
    
    /**
     * Creates a service in the external partner service
     * 
     * @param request The service creation request
     * @return The ID of the created service
     */
    @ActivityMethod(name = "StartEmbeddingWorkflow")
    void startEmbeddingWorkflow(String serviceId,
                                  CreateServiceRequest request);

}

// Made with Bob