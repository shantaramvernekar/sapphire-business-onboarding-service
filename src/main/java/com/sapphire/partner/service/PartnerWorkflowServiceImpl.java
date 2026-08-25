package com.sapphire.partner.service;

import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import com.sapphire.partner.dto.response.PartnerCreationResponse;
import com.sapphire.partner.dto.response.PartnerReviewResponse;
import com.sapphire.partner.dto.response.ReviewWebhook;
import com.sapphire.partner.dto.response.SignalResponse;
import com.sapphire.partner.dto.response.WorkflowStatusResponse;
import com.sapphire.partner.exception.PartnerException;
import com.sapphire.partner.model.entity.PartnerWebhook;
import com.sapphire.partner.repository.PartnerWebhookRepository;
import com.sapphire.partner.workflow.PartnerCreationWorkflow;
import io.temporal.api.common.v1.WorkflowExecution;
import io.temporal.api.enums.v1.WorkflowExecutionStatus;
import io.temporal.api.workflowservice.v1.DescribeWorkflowExecutionRequest;
import io.temporal.api.workflowservice.v1.DescribeWorkflowExecutionResponse;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.WorkflowStub;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of PartnerWorkflowService
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerWorkflowServiceImpl implements PartnerWorkflowService {
    
    private final WorkflowClient workflowClient;
    private final PartnerWebhookRepository webhookRepository;
    
    @Value("${temporal.task-queue}")
    private String taskQueue;
    
    @Value("${server.port:8080}")
    private String serverPort;
    
    @Override
    public PartnerCreationResponse startPartnerCreationWorkflow(CreatePartnerRequest request) {
        log.info("Starting partner creation workflow for user: {}", request.getUserId());
        
        try {
            // Create workflow options
            WorkflowOptions options = WorkflowOptions.newBuilder()
                .setTaskQueue(taskQueue)
                .setWorkflowExecutionTimeout(Duration.ofDays(7))
                .build();
            
            // Create workflow stub
            PartnerCreationWorkflow workflow = workflowClient.newWorkflowStub(
                PartnerCreationWorkflow.class,
                options
            );
            
            // Start workflow asynchronously
            WorkflowExecution execution = WorkflowClient.start(workflow::createPartner, request);
            String workflowId = execution.getWorkflowId();
            
            log.info("Workflow started with ID: {}", workflowId);
            
            // Wait for initial setup to complete (partner creation + webhook creation)
            // Poll until setup is complete with a reasonable timeout
            int maxAttempts = 60; // 60 seconds timeout
            int attempt = 0;
            String partnerId = null;
            
            while (attempt < maxAttempts) {
                try {
                    if (workflow.isSetupComplete()) {
                        partnerId = workflow.getPartnerId();
                        log.info("Initial setup complete, partner ID: {}", partnerId);
                        break;
                    }
                } catch (Exception e) {
                    // Workflow might not be ready yet, continue polling
                    log.debug("Setup not complete yet, attempt {}/{}", attempt + 1, maxAttempts);
                }
                
                try {
                    Thread.sleep(1000); // Wait 1 second between attempts
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted while waiting for workflow setup", e);
                }
                attempt++;
            }
            
            if (partnerId == null) {
                log.error("Workflow setup did not complete within timeout");
                throw new RuntimeException("Workflow setup timeout - partner creation took too long");
            }
            
            // Build response with webhook URLs
            String baseUrl = "http://localhost:" + serverPort + "/business-onboarding";
            PartnerCreationResponse response = PartnerCreationResponse.builder()
                .workflowId(workflowId)
                .partnerId(partnerId)
                .status("RUNNING")
                .activateUrl(baseUrl + "/partner-onboarding/workflows/" + workflowId + "/activate")
                .rejectUrl(baseUrl + "/partner-onboarding/workflows/" + workflowId + "/reject")
                .statusUrl(baseUrl + "/partner-onboarding/workflows/" + workflowId + "/status")
                .createdAt(LocalDateTime.now())
                .build();
            
            return response;
            
        } catch (Exception e) {
            log.error("Failed to start partner creation workflow", e);
            throw new RuntimeException("Failed to start workflow: " + e.getMessage(), e);
        }
    }
    
    @Override
    public SignalResponse sendActivateSignal(String workflowId, ActivatePartnerRequest request) {
        log.info("Sending ACTIVATE signal to workflow: {}", workflowId);
        
        try {
            // Get workflow stub
            PartnerCreationWorkflow workflow = workflowClient.newWorkflowStub(
                PartnerCreationWorkflow.class,
                workflowId
            );
            
            // Send signal (Temporal handles idempotency at workflow level)
            workflow.activatePartner(request);
            
            // Get partner ID from workflow
            String partnerId = workflow.getPartnerId();
            
            log.info("ACTIVATE signal sent to workflow: {}", workflowId);
            
            // Poll workflow status to check if it fails (with retries, it can take up to 30 seconds)
            int maxAttempts = 15; // 15 attempts * 2 seconds = 30 seconds max wait
            int attempt = 0;
            WorkflowExecutionStatus status = null;
            
            while (attempt < maxAttempts) {
                Thread.sleep(2000); // Wait 2 seconds between checks
                
                WorkflowStub untypedStub = WorkflowStub.fromTyped(workflow);
                DescribeWorkflowExecutionResponse description = workflowClient.getWorkflowServiceStubs()
                    .blockingStub()
                    .describeWorkflowExecution(
                        DescribeWorkflowExecutionRequest.newBuilder()
                            .setNamespace(workflowClient.getOptions().getNamespace())
                            .setExecution(WorkflowExecution.newBuilder()
                                .setWorkflowId(workflowId)
                                .build())
                            .build()
                    );
                
                status = description.getWorkflowExecutionInfo().getStatus();
                
                // Check if workflow failed
                if (status == WorkflowExecutionStatus.WORKFLOW_EXECUTION_STATUS_FAILED) {
                    log.error("Workflow failed after activation signal");
                    throw new RuntimeException("Partner activation failed - workflow execution failed");
                }
                
                // Check if workflow completed successfully
                if (status == WorkflowExecutionStatus.WORKFLOW_EXECUTION_STATUS_COMPLETED) {
                    log.info("Workflow completed successfully after activation");
                    break;
                }
                
                // If still running, continue polling
                log.debug("Workflow still running, attempt {}/{}", attempt + 1, maxAttempts);
                attempt++;
            }
            
            log.info("ACTIVATE signal processed successfully for workflow: {}", workflowId);
            
            return SignalResponse.builder()
                .workflowId(workflowId)
                .partnerId(partnerId)
                .status("ACTIVATED")
                .message("Partner activation signal sent successfully")
                .processedAt(LocalDateTime.now())
                .build();
                
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while waiting for workflow processing", e);
            throw new RuntimeException("Failed to send activation signal: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Failed to send ACTIVATE signal to workflow: {}", workflowId, e);
            throw new RuntimeException("Failed to send activation signal: " + e.getMessage(), e);
        }
    }
    
    @Override
    public SignalResponse sendRejectSignal(String workflowId, RejectPartnerRequest request) {
        log.info("Sending REJECT signal to workflow: {}", workflowId);
        
        try {
            // Get workflow stub
            PartnerCreationWorkflow workflow = workflowClient.newWorkflowStub(
                PartnerCreationWorkflow.class,
                workflowId
            );
            
            // Send signal (Temporal handles idempotency at workflow level)
            workflow.rejectPartner(request);
            
            // Get partner ID from workflow
            String partnerId = workflow.getPartnerId();
            
            log.info("REJECT signal sent to workflow: {}", workflowId);
            
            // Poll workflow status to check if it fails (with retries, it can take up to 30 seconds)
            int maxAttempts = 15; // 15 attempts * 2 seconds = 30 seconds max wait
            int attempt = 0;
            WorkflowExecutionStatus status = null;
            
            while (attempt < maxAttempts) {
                Thread.sleep(2000); // Wait 2 seconds between checks
                
                WorkflowStub untypedStub = WorkflowStub.fromTyped(workflow);
                DescribeWorkflowExecutionResponse description = workflowClient.getWorkflowServiceStubs()
                    .blockingStub()
                    .describeWorkflowExecution(
                        DescribeWorkflowExecutionRequest.newBuilder()
                            .setNamespace(workflowClient.getOptions().getNamespace())
                            .setExecution(WorkflowExecution.newBuilder()
                                .setWorkflowId(workflowId)
                                .build())
                            .build()
                    );
                
                status = description.getWorkflowExecutionInfo().getStatus();
                
                // Check if workflow failed
                if (status == WorkflowExecutionStatus.WORKFLOW_EXECUTION_STATUS_FAILED) {
                    log.error("Workflow failed after rejection signal");
                    throw new RuntimeException("Partner rejection failed - workflow execution failed");
                }
                
                // Check if workflow completed successfully
                if (status == WorkflowExecutionStatus.WORKFLOW_EXECUTION_STATUS_COMPLETED) {
                    log.info("Workflow completed successfully after rejection");
                    break;
                }
                
                // If still running, continue polling
                log.debug("Workflow still running, attempt {}/{}", attempt + 1, maxAttempts);
                attempt++;
            }
            
            log.info("REJECT signal processed successfully for workflow: {}", workflowId);
            
            return SignalResponse.builder()
                .workflowId(workflowId)
                .partnerId(partnerId)
                .status("REJECTED")
                .message("Partner rejection signal sent successfully")
                .processedAt(LocalDateTime.now())
                .build();
                
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while waiting for workflow processing", e);
            throw new RuntimeException("Failed to send rejection signal: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Failed to send REJECT signal to workflow: {}", workflowId, e);
            throw new RuntimeException("Failed to send rejection signal: " + e.getMessage(), e);
        }
    }
    
    @Override
    public WorkflowStatusResponse getWorkflowStatus(String workflowId) {
        log.info("Querying status for workflow: {}", workflowId);
        
        try {
            // Get workflow stub
            PartnerCreationWorkflow workflow = workflowClient.newWorkflowStub(
                PartnerCreationWorkflow.class,
                workflowId
            );
            
            // Query workflow state
            String currentState = workflow.getWorkflowState().name();
            String partnerId = workflow.getPartnerId();
            
            // Get workflow execution details
            WorkflowStub untypedStub = WorkflowStub.fromTyped(workflow);
            DescribeWorkflowExecutionResponse description = workflowClient.getWorkflowServiceStubs()
                .blockingStub()
                .describeWorkflowExecution(
                    DescribeWorkflowExecutionRequest.newBuilder()
                        .setNamespace(workflowClient.getOptions().getNamespace())
                        .setExecution(WorkflowExecution.newBuilder()
                            .setWorkflowId(workflowId)
                            .build())
                        .build()
                );
            
            WorkflowExecutionStatus status = description.getWorkflowExecutionInfo().getStatus();
            long startTime = description.getWorkflowExecutionInfo().getStartTime().getSeconds();
            
            // Get execution timeout from workflow type info (default is 7 days as per workflow options)
            long executionTimeoutSeconds = 7 * 24 * 60 * 60; // 7 days in seconds
            if (description.getWorkflowExecutionInfo().hasExecutionTime()) {
                long closeTime = description.getWorkflowExecutionInfo().getCloseTime().getSeconds();
                executionTimeoutSeconds = closeTime - startTime;
            }
            
            LocalDateTime startedAt = LocalDateTime.ofEpochSecond(startTime, 0, ZoneOffset.UTC);
            LocalDateTime timeoutAt = startedAt.plusSeconds(executionTimeoutSeconds);
            
            return WorkflowStatusResponse.builder()
                .workflowId(workflowId)
                .partnerId(partnerId)
                .status(status.name())
                .currentState(currentState)
                .startedAt(startedAt)
                .lastUpdatedAt(LocalDateTime.now())
                .timeoutAt(timeoutAt)
                .build();
                
        } catch (Exception e) {
            log.error("Failed to query workflow status: {}", workflowId, e);
            throw new RuntimeException("Failed to query workflow status: " + e.getMessage(), e);
        }
    }
    
    @Override
    public PartnerReviewResponse getPartnerReview(String partnerId) {
        log.info("Getting partner review for partner: {}", partnerId);
        
        try {
            // Query database for partner webhooks
            List<PartnerWebhook> webhooks = webhookRepository.findByPartnerId(partnerId);
            
            if (webhooks.isEmpty()) {
                log.error("No webhooks found for partner: {}", partnerId);
                throw new PartnerException("Partner not found or no webhooks available for partner: " + partnerId);
            }
            
            // Get the first webhook (there should only be one per partner)
            PartnerWebhook webhook = webhooks.get(0);
            String workflowId = webhook.getWorkflowId();
            
            // Build webhook URLs
            String baseUrl = "http://localhost:" + serverPort + "/business-onboarding/partner-onboarding";
            
            List<ReviewWebhook> reviewWebhooks = new ArrayList<>();
            
            // Add approved webhook
            reviewWebhooks.add(ReviewWebhook.builder()
                .type("approved")
                .webhookURL(baseUrl + "/workflows/" + workflowId + "/activate?userId=sarah.chen%40sapphirewellness.com&notes=Approved")
                .buttonName("Activate")
                .build());
            
            // Add rejected webhook
            reviewWebhooks.add(ReviewWebhook.builder()
                .type("rejected")
                .webhookURL(baseUrl + "/workflows/" + workflowId + "/reject?userId=sarah.chen%40sapphirewellness.com&notes=Rejected")
                .buttonName("Reject")
                .build());
            
            return PartnerReviewResponse.builder()
                .partnerId(partnerId)
                .review(reviewWebhooks)
                .build();
                
        } catch (PartnerException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to get partner review for: {}", partnerId, e);
            throw new RuntimeException("Failed to get partner review: " + e.getMessage(), e);
        }
    }
}

// Made with Bob
