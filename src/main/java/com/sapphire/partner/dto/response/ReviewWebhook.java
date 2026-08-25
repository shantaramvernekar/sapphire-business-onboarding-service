package com.sapphire.partner.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing a single webhook for partner review
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewWebhook {
    
    /**
     * Type of the webhook (approved/rejected)
     */
    private String type;
    
    /**
     * The webhook URL to trigger the action
     */
    private String webhookURL;
    
    /**
     * Display name for the button
     */
    private String buttonName;
}

// Made with Bob