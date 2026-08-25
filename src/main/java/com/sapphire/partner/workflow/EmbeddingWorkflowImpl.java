package com.sapphire.partner.workflow;

import com.sapphire.partner.activity.ServiceActivities;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.model.EmbeddingResponse;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;

/**
 * Child workflow implementation for generating embeddings asynchronously.
 * This workflow chains two activities:
 * 1. Generate embeddings from the embedding service
 * 2. Update the service with the generated embeddings via PUT endpoint
 */
public class EmbeddingWorkflowImpl implements EmbeddingWorkflow {
    
    private static final Logger logger = Workflow.getLogger(EmbeddingWorkflowImpl.class);

    // Activity stub with retry configuration
    private final ServiceActivities activities = Workflow.newActivityStub(
        ServiceActivities.class,
        ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofSeconds(30))
            .setRetryOptions(
                RetryOptions.newBuilder()
                    .setInitialInterval(Duration.ofSeconds(1))
                    .setMaximumInterval(Duration.ofSeconds(10))
                    .setBackoffCoefficient(2.0)
                    .setMaximumAttempts(3)
                    .build()
            )
            .build()
    );

    @Override
    public EmbeddingResponse generateEmbeddingForService(String serviceId, CreateServiceRequest request) {
        logger.info("Child workflow started: Generating embeddings for service: {}", serviceId);
        
        // Step 1: Generate embeddings from embedding service
        logger.info("Step 1: Calling embedding generation activity");
        EmbeddingResponse embeddingResponse = activities.generateEmbeddings(request);
        logger.info("Embeddings generated successfully");
        
        // Step 2: Update service with embeddings via PUT endpoint
        logger.info("Step 2: Updating service {} with embeddings", serviceId);
        activities.updateServiceWithEmbeddings(serviceId, embeddingResponse);
        logger.info("Service {} updated with embeddings successfully", serviceId);
        
        return embeddingResponse;
    }
}