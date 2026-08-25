package com.sapphire.partner.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO representing service review response with webhook details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceReviewResponse {
    
    /**
     * The service ID
     */
    private String serviceId;
    
    /**
     * List of review webhooks (approved/rejected)
     */
    private List<ReviewWebhook> review;
}

// Made with Bob