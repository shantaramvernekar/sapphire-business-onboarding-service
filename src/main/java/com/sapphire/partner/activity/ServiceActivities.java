package com.sapphire.partner.activity;

import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

/**
 * Activity interface for service-related operations
 */
@ActivityInterface
public interface ServiceActivities {
    
    /**
     * Creates a service in the external partner service
     * 
     * @param request The service creation request
     * @return The ID of the created service
     */
    @ActivityMethod(name = "CreateServiceInExternalSystem")
    String createServiceInExternalSystem(CreateServiceRequest request);
    
    /**
     * Creates a service webhook record in the database
     *
     * @param serviceId The service ID
     * @param workflowId The workflow ID
     * @return The created webhook record ID
     */
    @ActivityMethod(name = "CreateServiceWebhookRecord")
    String createServiceWebhookRecord(String serviceId, String workflowId);
    
    /**
     * Activates a service in the external system
     *
     * @param serviceId The service ID
     * @param request The activation request
     */
    @ActivityMethod(name = "ActivateService")
    void activateService(String serviceId, ActivateServiceRequest request);
    
    /**
     * Rejects a service in the external system
     *
     * @param serviceId The service ID
     * @param request The rejection request
     */
    @ActivityMethod(name = "RejectService")
    void rejectService(String serviceId, RejectServiceRequest request);
    
    /**
     * Updates the service webhook record timestamp in the database
     *
     * @param workflowId The workflow ID
     * @param processedBy The user who processed the webhook
     * @param notes Additional notes
     */
    @ActivityMethod(name = "UpdateServiceWebhookStatus")
    void updateServiceWebhookStatus(String workflowId, String processedBy, String notes);

    /**
     * Generates embeddings for the service using the external embedding service.
     *
     * @param request The service creation request containing spec + metadata
     * @return EmbeddingResponse payload
     */
    @ActivityMethod(name = "GenerateEmbeddings")
    com.sapphire.partner.model.EmbeddingResponse generateEmbeddings(CreateServiceRequest request);
    
    /**
     * Updates the service with generated embeddings via PUT endpoint.
     *
     * @param serviceId The service ID
     * @param embeddingResponse The embedding response containing vectors
     */
    @ActivityMethod(name = "UpdateServiceWithEmbeddings")
    void updateServiceWithEmbeddings(String serviceId, com.sapphire.partner.model.EmbeddingResponse embeddingResponse);
}

// Made with Bob