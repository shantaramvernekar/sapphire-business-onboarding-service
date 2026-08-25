package com.sapphire.partner.controller;

import com.sapphire.partner.dto.request.ActivateServiceRequest;
import com.sapphire.partner.dto.request.CreateServiceRequest;
import com.sapphire.partner.dto.request.RejectServiceRequest;
import com.sapphire.partner.dto.response.ServiceCreationResponse;
import com.sapphire.partner.dto.response.ServiceReviewResponse;
import com.sapphire.partner.dto.response.SignalResponse;
import com.sapphire.partner.dto.response.WorkflowStatusResponse;
import com.sapphire.partner.service.ServiceWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for service workflow operations
 */
@Slf4j
@RestController
@RequestMapping("/service-onboarding")
@RequiredArgsConstructor
public class ServiceController {
    
    private final ServiceWorkflowService serviceWorkflowService;
    
    /**
     * Start a new service creation workflow
     */
    @PostMapping("/services")
    public ResponseEntity<ServiceCreationResponse> createService(@RequestBody CreateServiceRequest request) {
        log.info("Received request to create service for user: {}", request.getUserId());
        
        try {
            ServiceCreationResponse response = serviceWorkflowService.startServiceCreationWorkflow(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            log.error("Error creating service workflow", e);
            throw new RuntimeException("Failed to create service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Send activate signal to a workflow
     */
    @GetMapping("/workflows/{workflowId}/activate")
    public ResponseEntity<SignalResponse> activateService(
            @PathVariable String workflowId,
            @RequestParam String userId,
            @RequestParam(required = false) String notes) {
        
        log.info("Received activate signal for workflow: {} from user: {}", workflowId, userId);
        
        try {
            ActivateServiceRequest request = ActivateServiceRequest.builder()
                .userId(userId)
                .notes(notes)
                .build();
            
            SignalResponse response = serviceWorkflowService.sendActivateSignal(workflowId, request);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error sending activate signal", e);
            throw new RuntimeException("Failed to activate service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Send reject signal to a workflow
     */
    @GetMapping("/workflows/{workflowId}/reject")
    public ResponseEntity<SignalResponse> rejectService(
            @PathVariable String workflowId,
            @RequestParam String userId,
            @RequestParam(required = false) String notes) {
        
        log.info("Received reject signal for workflow: {} from user: {}", workflowId, userId);
        
        try {
            RejectServiceRequest request = RejectServiceRequest.builder()
                .userId(userId)
                .notes(notes)
                .build();
            
            SignalResponse response = serviceWorkflowService.sendRejectSignal(workflowId, request);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error sending reject signal", e);
            throw new RuntimeException("Failed to reject service: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get workflow status
     */
    @GetMapping("/workflows/{workflowId}/status")
    public ResponseEntity<WorkflowStatusResponse> getWorkflowStatus(@PathVariable String workflowId) {
        log.info("Received request for workflow status: {}", workflowId);
        
        try {
            WorkflowStatusResponse response = serviceWorkflowService.getWorkflowStatus(workflowId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error getting workflow status", e);
            throw new RuntimeException("Failed to get workflow status: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets service review webhook details
     *
     * @param serviceId The service ID
     * @return Response containing webhook URLs for approval and rejection
     */
    @GetMapping("/service/{serviceId}/review")
    public ResponseEntity<ServiceReviewResponse> getServiceReview(
            @PathVariable String serviceId) {
        
        log.info("Received service review request for service: {}", serviceId);
        
        try {
            ServiceReviewResponse response = serviceWorkflowService.getServiceReview(serviceId);
            log.info("Service review retrieved for: {}", serviceId);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to get service review for: {}", serviceId, e);
            throw e;
        }
    }
}

// Made with Bob