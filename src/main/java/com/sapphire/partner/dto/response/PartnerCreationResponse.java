package com.sapphire.partner.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for partner creation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCreationResponse {
    
    @JsonProperty("partnerId")
    private String partnerId;
    
    @JsonProperty("workflowId")
    private String workflowId;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("activateUrl")
    private String activateUrl;
    
    @JsonProperty("rejectUrl")
    private String rejectUrl;
    
    @JsonProperty("statusUrl")
    private String statusUrl;
    
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
}

// Made with Bob
