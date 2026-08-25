package com.sapphire.partner.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for workflow status query
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowStatusResponse {
    
    @JsonProperty("workflowId")
    private String workflowId;
    
    @JsonProperty("partnerId")
    private String partnerId;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("currentState")
    private String currentState;
    
    @JsonProperty("startedAt")
    private LocalDateTime startedAt;
    
    @JsonProperty("lastUpdatedAt")
    private LocalDateTime lastUpdatedAt;
    
    @JsonProperty("timeoutAt")
    private LocalDateTime timeoutAt;
}

// Made with Bob
