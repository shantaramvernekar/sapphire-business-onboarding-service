package com.sapphire.partner.controller;

import com.sapphire.partner.dto.request.ActivatePartnerRequest;
import com.sapphire.partner.dto.request.CreatePartnerRequest;
import com.sapphire.partner.dto.request.RejectPartnerRequest;
import com.sapphire.partner.dto.response.PartnerCreationResponse;
import com.sapphire.partner.dto.response.PartnerReviewResponse;
import com.sapphire.partner.dto.response.SignalResponse;
import com.sapphire.partner.dto.response.WorkflowStatusResponse;
import com.sapphire.partner.service.PartnerWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for partner onboarding operations
 */
@Slf4j
@RestController
@RequestMapping("/partner-onboarding")
@RequiredArgsConstructor
public class PartnerController {
    
    private final PartnerWorkflowService workflowService;
    
    /**
     * Creates a new partner and starts the onboarding workflow
     * 
     * @param request The partner creation request
     * @return Response with workflow ID and webhook URLs
     */
    @PostMapping("/partners")
    public ResponseEntity<PartnerCreationResponse> createPartner(
            @Valid @RequestBody CreatePartnerRequest request) {
        
        log.info("Received partner creation request for user: {}", request.getUserId());
        
        try {
            PartnerCreationResponse response = workflowService.startPartnerCreationWorkflow(request);
            log.info("Partner creation workflow started: {}", response.getWorkflowId());
            
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
            
        } catch (Exception e) {
            log.error("Failed to create partner", e);
            throw e;
        }
    }
    
    /**
     * Activates a partner by sending ACTIVATE signal to the workflow
     * 
     * @param workflowId The workflow ID
     * @param userId Optional user ID who is activating
     * @param notes Optional notes for activation
     * @return Response indicating activation signal was sent
     */
    @GetMapping("/workflows/{workflowId}/activate")
    public ResponseEntity<SignalResponse> activatePartner(
            @PathVariable String workflowId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String notes) {
        
        log.info("Received activation request for workflow: {}", workflowId);
        
        try {
            ActivatePartnerRequest request = ActivatePartnerRequest.builder()
                .userId(userId)
                .notes(notes)
                .build();
            
            SignalResponse response = workflowService.sendActivateSignal(workflowId, request);
            log.info("Activation signal sent for workflow: {}", workflowId);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to activate partner for workflow: {}", workflowId, e);
            throw e;
        }
    }
    
    /**
     * Rejects a partner by sending REJECT signal to the workflow
     * 
     * @param workflowId The workflow ID
     * @param userId Optional user ID who is rejecting
     * @param reason Optional reason for rejection
     * @return Response indicating rejection signal was sent
     */
    @GetMapping("/workflows/{workflowId}/reject")
    public ResponseEntity<SignalResponse> rejectPartner(
            @PathVariable String workflowId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String reason) {
        
        log.info("Received rejection request for workflow: {}", workflowId);
        
        try {
            RejectPartnerRequest request = RejectPartnerRequest.builder()
                .userId(userId)
                .reason(reason)
                .build();
            
            SignalResponse response = workflowService.sendRejectSignal(workflowId, request);
            log.info("Rejection signal sent for workflow: {}", workflowId);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to reject partner for workflow: {}", workflowId, e);
            throw e;
        }
    }
    
    /**
     * Queries the status of a workflow
     *
     * @param workflowId The workflow ID
     * @return The current workflow status
     */
    @GetMapping("/workflows/{workflowId}/status")
    public ResponseEntity<WorkflowStatusResponse> getWorkflowStatus(
            @PathVariable String workflowId) {
        
        log.info("Received status query for workflow: {}", workflowId);
        
        try {
            WorkflowStatusResponse response = workflowService.getWorkflowStatus(workflowId);
            log.info("Workflow status retrieved for: {}", workflowId);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to get workflow status for: {}", workflowId, e);
            throw e;
        }
    }
    
    /**
     * Gets partner review webhook details
     *
     * @param partnerId The partner ID
     * @return Response containing webhook URLs for approval and rejection
     */
    @GetMapping("/partner/{partnerId}/review")
    public ResponseEntity<PartnerReviewResponse> getPartnerReview(
            @PathVariable String partnerId) {
        
        log.info("Received partner review request for partner: {}", partnerId);
        
        try {
            PartnerReviewResponse response = workflowService.getPartnerReview(partnerId);
            log.info("Partner review retrieved for: {}", partnerId);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to get partner review for: {}", partnerId, e);
            throw e;
        }
    }
}

// Made with Bob
