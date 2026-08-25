package com.sapphire.partner.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Request DTO for rejecting a partner
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RejectPartnerRequest implements Serializable {
    
    @JsonProperty("userId")
    private String userId;
    
    @JsonProperty("reason")
    private String reason;
}

// Made with Bob
