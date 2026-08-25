package com.sapphire.partner.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sapphire.partner.model.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Request DTO for creating a new partner
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePartnerRequest implements Serializable {
    
    @NotBlank(message = "User ID is required")
    @Email(message = "User ID must be a valid email")
    @JsonProperty("userId")
    private String userId;
    
    @JsonProperty("status")
    private String status;
    
    @NotNull(message = "Partner specification is required")
    @Valid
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
