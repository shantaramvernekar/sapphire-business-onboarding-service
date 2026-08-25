package com.sapphire.partner.workflow;

import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.model.EmbeddingResponse;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 * Child workflow for generating embeddings asynchronously.
 */
@WorkflowInterface
public interface EmbeddingWorkflow {

    /**
     * Generates embeddings for the given service and updates the service with the result.
     *
     * @param serviceId The service ID to update
     * @param request The service creation request
     * @return The embedding response
     */
    @WorkflowMethod
    EmbeddingResponse generateEmbeddingForService(String serviceId, CreateServiceRequest request);
}