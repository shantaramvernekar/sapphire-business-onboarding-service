package com.sapphire.partner.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for activating a service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivateServiceRequest {
    private String userId;
    private String notes;
}

// Made with Bob