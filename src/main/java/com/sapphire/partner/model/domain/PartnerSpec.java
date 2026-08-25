package com.sapphire.partner.model.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Represents the specification details of a partner
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerSpec implements Serializable {
    
    @JsonProperty("partnerCode")
    private String partnerCode;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("partnerType")
    private String partnerType;
    
    @JsonProperty("contactEmail")
    private String contactEmail;
    
    @JsonProperty("contactPhone")
    private String contactPhone;
    
    @JsonProperty("country")
    private String country;
    
    @JsonProperty("timezone")
    private String timezone;
}

// Made with Bob
