package com.sapphire.partner.client;

import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;

/**
 * Client interface for interacting with external partner service
 */
public interface PartnerServiceClient {
    
    /**
     * Creates a partner in the external partner service
     *
     * @param request The partner creation request
     * @return The ID of the created partner
     */
    String createPartner(CreatePartnerRequest request);
    
    /**
     * Activates a partner in the external partner service
     *
     * @param partnerId The partner ID
     * @param request The activation request
     */
    void activatePartner(String partnerId, ActivatePartnerRequest request);
    
    /**
     * Rejects a partner (updates status to REJECTED)
     *
     * @param partnerId The partner ID
     * @param request The rejection request
     */
    void rejectPartner(String partnerId, RejectPartnerRequest request);
    
    /**
     * Creates a service in the external partner service
     *
     * @param request The service creation request
     * @return The ID of the created service
     */
    String createService(CreateServiceRequest request);
    
    /**
     * Activates a service in the external partner service
     *
     * @param serviceId The service ID
     * @param request The activation request
     */
    void activateService(String serviceId, ActivateServiceRequest request);
    
    /**
     * Rejects a service (updates status to REJECTED)
     *
     * @param serviceId The service ID
     * @param request The rejection request
     */
    void rejectService(String serviceId, RejectServiceRequest request);
    
    /**
     * Updates a service with generated embeddings
     *
     * @param serviceId The service ID
     * @param embeddingResponse The embedding response containing vectors
     */
    void updateServiceEmbeddings(String serviceId, com.sapphire.partner.model.EmbeddingResponse embeddingResponse);
}

// Made with Bob
