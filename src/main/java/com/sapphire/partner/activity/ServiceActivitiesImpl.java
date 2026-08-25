package com.sapphire.partner.activity;

import com.sapphire.partner.client.PartnerServiceClient;
import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;
import com.sapphire.partner.model.entity.ServiceWebhook;
import com.sapphire.partner.repository.ServiceWebhookRepository;
import io.temporal.activity.Activity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import org.springframework.web.client.RestTemplate;
import com.sapphire.partner.model.EmbeddingRequest;
import com.sapphire.partner.model.EmbeddingResponse;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;

/**
 * Implementation of ServiceActivities
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ServiceActivitiesImpl implements ServiceActivities {
    
    private final PartnerServiceClient partnerServiceClient;
    private final ServiceWebhookRepository webhookRepository;
    private final RestTemplate restTemplate;
    @Value("${partner-service.embedding-service-url}")
    private String embeddingServiceUrl;
    
    @Override
    public String createServiceInExternalSystem(CreateServiceRequest request) {
        log.info("Activity: Creating service in external system for user: {}", request.getUserId());
        
        try {
            // Call external partner service to create service
            String serviceId = partnerServiceClient.createService(request);
            
            log.info("Activity: Service created successfully with ID: {}", serviceId);
            return serviceId;
            
        } catch (Exception e) {
            log.error("Activity: Failed to create service in external system", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public String createServiceWebhookRecord(String serviceId, String workflowId) {
        log.info("Activity: Creating service webhook record for service: {}, workflow: {}", serviceId, workflowId);
        
        try {
            // Check if webhook already exists (idempotency)
            if (webhookRepository.existsByWorkflowId(workflowId)) {
                log.info("Activity: Webhook record already exists for workflow: {}", workflowId);
                return workflowId; // Return workflowId as identifier
            }
            
            // Create new webhook record with current timestamp
            LocalDateTime now = LocalDateTime.now();
            ServiceWebhook webhook = ServiceWebhook.builder()
                .serviceId(serviceId)
                .workflowId(workflowId)
                .createdAt(now)
                .updatedAt(now)
                .build();
            
            webhookRepository.save(webhook);
            
            log.info("Activity: Webhook record created for workflow: {}", workflowId);
            return workflowId;
            
        } catch (Exception e) {
            log.error("Activity: Failed to create webhook record", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public void activateService(String serviceId, ActivateServiceRequest request) {
        log.info("Activity: Activating service {}", serviceId);
        
        try {
            partnerServiceClient.activateService(serviceId, request);
            log.info("Activity: Service {} activated successfully", serviceId);
            
        } catch (Exception e) {
            log.error("Activity: Failed to activate service", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public void rejectService(String serviceId, RejectServiceRequest request) {
        log.info("Activity: Rejecting service {}", serviceId);
        
        try {
            partnerServiceClient.rejectService(serviceId, request);
            log.info("Activity: Service {} rejected successfully", serviceId);
            
        } catch (Exception e) {
            log.error("Activity: Failed to reject service", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public void updateServiceWebhookStatus(String workflowId, String processedBy, String notes) {
        log.info("Activity: Updating service webhook timestamp for workflow: {}", workflowId);
        
        try {
            ServiceWebhook webhook = webhookRepository.findByWorkflowId(workflowId)
                .orElseThrow(() -> new RuntimeException("Webhook not found for workflow: " + workflowId));
            
            // Update webhook timestamp
            webhook.setUpdatedAt(LocalDateTime.now());
            
            webhookRepository.save(webhook);
            
            log.info("Activity: Webhook timestamp updated successfully");
            
        } catch (Exception e) {
            log.error("Activity: Failed to update webhook timestamp", e);
            throw Activity.wrap(e);
        }
    }
    @Override
    public EmbeddingResponse generateEmbeddings(CreateServiceRequest request) {
        log.info("Activity: Generating embeddings for serviceCode: {}",
                 request.getSpec() != null ? request.getSpec().getServiceCode() : "null");

        try {
            // Extract spec and metadata with null safety
            var spec = request.getSpec();
            var metadata = request.getMetadata();

            String id = spec != null ? spec.getServiceCode() : "unknown";

            // Build fields object
            EmbeddingRequest.Fields fields = EmbeddingRequest.Fields.builder()
                .name(spec != null ? spec.getName() : "")
                .category(spec != null ? spec.getCategory() : "")
                .serviceType(spec != null ? spec.getServiceType() : "")
                .description(spec != null ? spec.getDescription() : "")
                .labels(metadata != null && metadata.getLabels() != null ? metadata.getLabels() : Map.of())
                .tags(metadata != null && metadata.getTags() != null ? metadata.getTags() : List.of())
                .annotations(metadata != null && metadata.getAnnotations() != null ? metadata.getAnnotations() : Map.of())
                .build();

            // Build single document
            EmbeddingRequest.Document doc = EmbeddingRequest.Document.builder()
                .id(id)
                .fields(fields)
                .build();

            // Build the full embedding request
            EmbeddingRequest embeddingRequest = EmbeddingRequest.builder()
                .model("mxbai-embed-large")
                .normalize(true)
                .documents(List.of(doc))
                .build();

            log.info("Activity: Embedding request payload: {}", embeddingRequest);

            String url = embeddingServiceUrl;

            EmbeddingResponse response =
                restTemplate.postForObject(url, embeddingRequest, EmbeddingResponse.class);

            log.info("Activity: Embedding response received: {}", response);

            return response;

        } catch (Exception e) {
            log.error("Activity: Failed to generate embeddings", e);
            throw Activity.wrap(e);
        }
    }
    
    @Override
    public void updateServiceWithEmbeddings(String serviceId, EmbeddingResponse embeddingResponse) {
        log.info("Activity: Updating service {} with embeddings", serviceId);
        
        try {
            // Call partner service PUT endpoint to update service with embeddings
            partnerServiceClient.updateServiceEmbeddings(serviceId, embeddingResponse);
            log.info("Activity: Service {} updated with embeddings successfully", serviceId);
            
        } catch (Exception e) {
            log.error("Activity: Failed to update service with embeddings", e);
            throw Activity.wrap(e);
        }
    }

}

// Made with Bob
