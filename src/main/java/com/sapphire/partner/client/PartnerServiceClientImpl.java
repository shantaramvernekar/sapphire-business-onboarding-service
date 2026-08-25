package com.sapphire.partner.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of PartnerServiceClient using WebClient
 */
@Slf4j
@Component
public class PartnerServiceClientImpl implements PartnerServiceClient {
    
    private final WebClient webClient;
    
    public PartnerServiceClientImpl(@Value("${partner-service.base-url}") String baseUrl) {
        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .build();
    }
    
    @Override
    public String createPartner(CreatePartnerRequest request) {
        log.info("Calling external partner service to create partner");
        
        try {
            JsonNode response = webClient.post()
                .uri("/partners")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
            
            if (response != null && response.has("id")) {
                String partnerId = response.get("id").asText();
                log.info("Partner created successfully with ID: {}", partnerId);
                return partnerId;
            } else {
                throw new RuntimeException("Failed to extract partner ID from response");
            }
            
        } catch (Exception e) {
            log.error("Error creating partner in external system", e);
            throw new RuntimeException("Failed to create partner: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void activatePartner(String partnerId, ActivatePartnerRequest request) {
        log.info("Calling external partner service to activate partner: {}", partnerId);
        
        try {
            Map<String, Object> requestBody = new HashMap<>();
            if (request != null) {
                requestBody.put("userId", request.getUserId());
                requestBody.put("notes", request.getNotes());
            }
            
            webClient.post()
                .uri("/partners/{partnerId}/activate", partnerId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
            
            log.info("Partner {} activated successfully", partnerId);
            
        } catch (Exception e) {
            log.error("Error activating partner in external system", e);
            throw new RuntimeException("Failed to activate partner: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void rejectPartner(String partnerId, RejectPartnerRequest request) {
        log.info("Calling external partner service to reject partner: {}", partnerId);
        
        try {
            Map<String, Object> requestBody = new HashMap<>();
            if (request != null) {
                requestBody.put("userId", request.getUserId());
                requestBody.put("notes", request.getReason());
            }
            
            webClient.post()
                .uri("/partners/{partnerId}/reject", partnerId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
            
            log.info("Partner {} rejected successfully", partnerId);
            
        } catch (Exception e) {
            log.error("Error rejecting partner in external system", e);
            throw new RuntimeException("Failed to reject partner: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String createService(CreateServiceRequest request) {
        log.info("Calling external partner service to create service for partner: {}", request.getPartnerId());
        
        try {
            JsonNode response = webClient.post()
                .uri("/partner-services/partners/{partnerId}/services", request.getPartnerId())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
            
            if (response != null && response.has("id")) {
                String serviceId = response.get("id").asText();
                log.info("Service created successfully with ID: {}", serviceId);
                return serviceId;
            } else {
                throw new RuntimeException("Failed to extract service ID from response");
            }
            
        } catch (Exception e) {
            log.error("Error creating service in external system", e);
            throw new RuntimeException("Failed to create service: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void activateService(String serviceId, ActivateServiceRequest request) {
        log.info("Calling external partner service to activate service: {}", serviceId);
        
        try {
            Map<String, Object> requestBody = new HashMap<>();
            if (request != null) {
                requestBody.put("userId", request.getUserId());
                requestBody.put("notes", request.getNotes());
            }
            log.info("Request body: {}", requestBody);
            
            webClient.post()
                .uri("/partner-services/services/{serviceId}/activate", serviceId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
            
            log.info("Service {} activated successfully", serviceId);
            
        } catch (Exception e) {
            log.error("Error activating service in external system", e);
            throw new RuntimeException("Failed to activate service: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void rejectService(String serviceId, RejectServiceRequest request) {
        log.info("Calling external partner service to reject service: {}", serviceId);
        
        try {
            Map<String, Object> requestBody = new HashMap<>();
            if (request != null) {
                requestBody.put("userId", request.getUserId());
                requestBody.put("notes", request.getNotes());
            }
            
            webClient.post()
                .uri("/partner-services/services/{serviceId}/reject", serviceId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
            
            log.info("Service {} rejected successfully", serviceId);
            
        } catch (Exception e) {
            log.error("Error rejecting service in external system", e);
            throw new RuntimeException("Failed to reject service: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void updateServiceEmbeddings(String serviceId, com.sapphire.partner.model.EmbeddingResponse embeddingResponse) {
        log.info("Calling external partner service to update service {} with embeddings", serviceId);
        
        try {
            // Extract embedding vector from response
            // The embedding response contains a list of data entries, each with an embedding array
            java.util.List<Double> embeddingVector = new java.util.ArrayList<>();
            if (embeddingResponse != null && embeddingResponse.getData() != null && !embeddingResponse.getData().isEmpty()) {
                // Get the first data entry's embedding
                embeddingVector = embeddingResponse.getData().get(0).getEmbedding();
            }
            
            // Build request body with userId and embedding array
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("userId", "system"); // System user for automated embedding updates
            requestBody.put("embedding", embeddingVector);
            
            log.info("Updating service {} with embedding vector of size: {}", serviceId, embeddingVector.size());
            
            webClient.patch()
                .uri("/partner-services/services/{serviceId}", serviceId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
            
            log.info("Service {} updated with embeddings successfully", serviceId);
            
        } catch (Exception e) {
            log.error("Error updating service with embeddings in external system", e);
            throw new RuntimeException("Failed to update service with embeddings: " + e.getMessage(), e);
        }
    }
}

// Made with Bob
