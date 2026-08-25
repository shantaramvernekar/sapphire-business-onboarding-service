package com.sapphire.partner.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO representing partner review response with webhook details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerReviewResponse {
    
    /**
     * The partner ID
     */
    private String partnerId;
    
    /**
     * List of review webhooks (approved/rejected)
     */
    private List<ReviewWebhook> review;
}

// Made with Bob