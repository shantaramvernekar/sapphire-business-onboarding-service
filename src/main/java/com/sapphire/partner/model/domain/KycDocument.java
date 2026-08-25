package com.sapphire.partner.model.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a KYC document for partner verification
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KycDocument implements Serializable {
    
    private String id;
    
    @JsonProperty("documentType")
    private String documentType;
    
    @JsonProperty("documentNumber")
    private String documentNumber;
    
    @JsonProperty("documentUrl")
    private String documentUrl;
    
    @JsonProperty("verificationStatus")
    private String verificationStatus;
    
    @JsonProperty("verifiedAt")
    private LocalDateTime verifiedAt;
    
    @JsonProperty("verifiedBy")
    private String verifiedBy;
}

// Made with Bob
