package com.sapphire.partner.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for service creation workflow
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCreationResponse {
    private String workflowId;
    private String serviceId;
    private String status;
    private String activateUrl;
    private String rejectUrl;
    private String statusUrl;
    private LocalDateTime createdAt;
}

// Made with Bob