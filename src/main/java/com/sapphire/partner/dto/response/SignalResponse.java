package com.sapphire.partner.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for signal operations (activate/reject)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignalResponse {
    
    @JsonProperty("workflowId")
    private String workflowId;
    
    @JsonProperty("partnerId")
    private String partnerId;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("processedAt")
    private LocalDateTime processedAt;
}

// Made with Bob
