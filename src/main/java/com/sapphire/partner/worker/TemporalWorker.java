package com.sapphire.partner.worker;

import com.sapphire.partner.activity.EmbeddingStarterActivityImpl;
import com.sapphire.partner.activity.PartnerActivitiesImpl;
import com.sapphire.partner.activity.ServiceActivitiesImpl;
import com.sapphire.partner.workflow.EmbeddingWorkflowImpl;
import com.sapphire.partner.workflow.PartnerCreationWorkflowImpl;
import com.sapphire.partner.workflow.ServiceCreationWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Temporal worker that registers and executes workflows and activities
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TemporalWorker {
    
    private final WorkflowClient workflowClient;
    private final PartnerActivitiesImpl partnerActivities;
    private final ServiceActivitiesImpl serviceActivities;
    private final EmbeddingStarterActivityImpl embeddingStarterActivity;
    
    @Value("${temporal.task-queue}")
    private String taskQueue;
    
    private WorkerFactory workerFactory;
    
    /**
     * Initializes and starts the Temporal worker
     */
    @PostConstruct
    public void start() {
        log.info("Starting Temporal worker for task queue: {}", taskQueue);
        
        try {
            // Create worker factory
            workerFactory = WorkerFactory.newInstance(workflowClient);
            
            // Create worker for the task queue
            Worker worker = workerFactory.newWorker(taskQueue);
            
            // Register workflow implementations
            worker.registerWorkflowImplementationTypes(
                PartnerCreationWorkflowImpl.class,
                ServiceCreationWorkflowImpl.class,
                EmbeddingWorkflowImpl.class
            );
            log.info("Registered workflows: PartnerCreationWorkflowImpl, ServiceCreationWorkflowImpl, EmbeddingWorkflowImpl");
            
            // Register activity implementations
            worker.registerActivitiesImplementations(partnerActivities, serviceActivities, embeddingStarterActivity);
            log.info("Registered activities: PartnerActivitiesImpl, ServiceActivitiesImpl, EmbeddingStarterActivity");
            
            // Start the worker
            workerFactory.start();
            log.info("Temporal worker started successfully");
            
        } catch (Exception e) {
            log.error("Failed to start Temporal worker", e);
            throw new RuntimeException("Failed to start Temporal worker", e);
        }
    }
    
    /**
     * Shuts down the Temporal worker gracefully
     */
    @PreDestroy
    public void shutdown() {
        log.info("Shutting down Temporal worker");
        
        if (workerFactory != null) {
            workerFactory.shutdown();
            log.info("Temporal worker shut down successfully");
        }
    }
}

// Made with Bob
