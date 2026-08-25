package com.sapphire.partner.model.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a partner entity with all its details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Partner implements Serializable {
    
    @JsonProperty("userId")
    private String userId;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("spec")
    private PartnerSpec spec;
    
    @JsonProperty("metadata")
    private Metadata metadata;
    
    @JsonProperty("addresses")
    private List<Address> addresses;
    
    @JsonProperty("kycDocuments")
    private List<KycDocument> kycDocuments;
    
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    
    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
}

// Made with Bob
