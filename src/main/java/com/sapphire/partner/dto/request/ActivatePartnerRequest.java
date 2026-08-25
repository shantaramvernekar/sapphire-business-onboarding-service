package com.sapphire.partner.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Request DTO for activating a partner
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivatePartnerRequest implements Serializable {
    
    @JsonProperty("userId")
    private String userId;
    
    @JsonProperty("notes")
    private String notes;
}

// Made with Bob
