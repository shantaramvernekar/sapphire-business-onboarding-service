package com.sapphire.partner.workflow;

import com.sapphire.partner.activity.EmbeddingStarterActivity;
import com.sapphire.partner.activity.ServiceActivities;
import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;
import com.sapphire.partner.model.EmbeddingResponse;
import com.sapphire.partner.model.domain.ServiceStatus;
import com.sapphire.partner.model.domain.WorkflowState;
import io.temporal.activity.ActivityOptions;
import io.temporal.api.common.v1.WorkflowExecution;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;
import io.temporal.workflow.ChildWorkflowOptions;
import io.temporal.api.enums.v1.ParentClosePolicy;
import org.slf4j.Logger;
import io.temporal.workflow.Async;
import io.temporal.workflow.Promise;

import java.time.Duration;

/**
 * Implementation of the service creation workflow
 */
public class ServiceCreationWorkflowImpl implements ServiceCreationWorkflow {
    
    private static final Logger logger = Workflow.getLogger(ServiceCreationWorkflowImpl.class);
    
    // Workflow state
    private WorkflowState currentState = WorkflowState.CREATED;
    private String serviceId;
    private boolean activated = false;
    private boolean rejected = false;
    private boolean setupComplete = false;
    private ActivateServiceRequest activateRequest;
    private RejectServiceRequest rejectRequest;
    
    // Activity stub with retry configuration
    private final ServiceActivities activities = Workflow.newActivityStub(
        ServiceActivities.class,
        ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofSeconds(30))
            .setRetryOptions(RetryOptions.newBuilder()
                .setInitialInterval(Duration.ofSeconds(1))
                .setMaximumInterval(Duration.ofSeconds(10))
                .setBackoffCoefficient(2.0)
                .setMaximumAttempts(3)
                .build())
            .build()
    );
    
    @Override
    public ServiceCreationResult createService(CreateServiceRequest request) {
        logger.info("Starting service creation workflow for user: {}", request.getUserId());
        
        try {
            // Step 1: Create service in external system with DRAFT status
            logger.info("Step 1: Creating service in external system");
            serviceId = activities.createServiceInExternalSystem(request);
            currentState = WorkflowState.PARTNER_CREATED;
            logger.info("Service created with ID: {}", serviceId);
            
            // Step 2: Create webhook record in database
            logger.info("Step 2: Creating webhook record");
            String workflowId = Workflow.getInfo().getWorkflowId();
            activities.createServiceWebhookRecord(serviceId, workflowId);
            currentState = WorkflowState.WEBHOOK_CREATED;
            logger.info("Webhook record created for workflow: {}", workflowId);
            
            // Mark setup as complete - this allows the API to return
            setupComplete = true;
            logger.info("Initial setup complete, service ID: {}", serviceId);
            
            // Step 3: Wait for signal with 7-day timeout
            logger.info("Step 3: Waiting for approval signal (timeout: 7 days)");
            currentState = WorkflowState.AWAITING_APPROVAL;
            
            boolean signalReceived = Workflow.await(
                Duration.ofDays(7),
                () -> activated || rejected
            );
            
            // Step 4: Process based on signal received
            if (activated) {
                logger.info("ACTIVATE signal received, updating service status");
                currentState = WorkflowState.ACTIVATED;
                
                // Activate service
                activities.activateService(serviceId, activateRequest);
                
                // Update webhook record
                activities.updateServiceWebhookStatus(
                    workflowId,
                    activateRequest != null ? activateRequest.getUserId() : null,
                    activateRequest != null ? activateRequest.getNotes() : null
                );
                
//                // Generate embeddings asynchronously via child workflow
//                // Child workflow will: 1) Generate embeddings, 2) Call PUT endpoint with result
//                String parentTaskQueue = Workflow.getInfo().getTaskQueue();
//                logger.info("Starting embedding child workflow on task queue: {}", parentTaskQueue);
//
//                ChildWorkflowOptions childOptions = ChildWorkflowOptions.newBuilder()
//                    .setTaskQueue(parentTaskQueue)
//                    .setWorkflowId("embedding-" + serviceId + "-" + System.currentTimeMillis())
//                    .setParentClosePolicy(ParentClosePolicy.PARENT_CLOSE_POLICY_ABANDON)
//                    .build();
//
//                EmbeddingWorkflow child = Workflow.newChildWorkflowStub(EmbeddingWorkflow.class, childOptions);
//
//                // Get child execution promise BEFORE starting
//                Promise<WorkflowExecution> childExecution =
//                        Workflow.getWorkflowExecution(child);
//
//                // Start child workflow asynchronously by calling the method
//                // This returns a Promise that we don't wait for (fire and forget)
//                Promise<Void> completion =Async.procedure(child::generateEmbeddingForService, serviceId, request);
//
//                childExecution.get();
//
//                logger.info("Child workflow started with RunId: {}",
//                        childExecution.get().getRunId());
//
//                // Tell Temporal parent does NOT care about completion
//                completion.handle((r, e) -> null);
//
//               // logger.info("Embedding child workflow started for service: {}", serviceId);
//
//                Workflow.await(() -> completion.isCompleted());

                EmbeddingStarterActivity activity =
                        Workflow.newActivityStub(
                                EmbeddingStarterActivity.class,
                                ActivityOptions.newBuilder()
                                        .setStartToCloseTimeout(Duration.ofMinutes(1))
                                        .build()
                        );

                activity.startEmbeddingWorkflow(serviceId, request);

                logger.info("Service {} activated successfully", serviceId);
                return ServiceCreationResult.builder()
                    .serviceId(serviceId)
                    .status(ServiceStatus.ACTIVE)
                    .message("Service activated successfully")
                    .build();

            } else if (rejected) {
                logger.info("REJECT signal received, updating service status");
                currentState = WorkflowState.REJECTED;

                // Reject service
                activities.rejectService(serviceId, rejectRequest);

                // Update webhook record
                activities.updateServiceWebhookStatus(
                    workflowId,
                    rejectRequest != null ? rejectRequest.getUserId() : null,
                    rejectRequest != null ? rejectRequest.getNotes() : null
                );
                
                logger.info("Service {} rejected", serviceId);
                return ServiceCreationResult.builder()
                    .serviceId(serviceId)
                    .status(ServiceStatus.REJECTED)
                    .message("Service rejected: " + (rejectRequest != null ? rejectRequest.getNotes() : "No reason provided"))
                    .build();
                    
            } else {
                // Timeout occurred
                logger.warn("Workflow timed out waiting for signal");
                currentState = WorkflowState.TIMED_OUT;
                
                return ServiceCreationResult.builder()
                    .serviceId(serviceId)
                    .status(ServiceStatus.DRAFT)
                    .message("Workflow timed out - service remains in DRAFT status")
                    .build();
            }
            
        } catch (Exception e) {
            logger.error("Error in service creation workflow", e);
            throw e;
        }
    }
    
    @Override
    public void activateService(ActivateServiceRequest request) {
        logger.info("Received ACTIVATE signal from user: {}", request.getUserId());
        
        // Only activate if not already rejected
        if (!rejected) {
            this.activateRequest = request;
            this.activated = true;
            logger.info("Service activation signal accepted");
        } else {
            logger.warn("Cannot activate - service already rejected");
        }
    }
    
    @Override
    public void rejectService(RejectServiceRequest request) {
        logger.info("Received REJECT signal from user: {}", request.getUserId());
        
        // Only reject if not already activated
        if (!activated) {
            this.rejectRequest = request;
            this.rejected = true;
            logger.info("Service rejection signal accepted");
        } else {
            logger.warn("Cannot reject - service already activated");
        }
    }
    
    @Override
    public WorkflowState getWorkflowState() {
        return currentState;
    }
    
    @Override
    public String getServiceId() {
        return serviceId;
    }
    
    @Override
    public boolean isSetupComplete() {
        return setupComplete;
    }
}

// Made with Bob