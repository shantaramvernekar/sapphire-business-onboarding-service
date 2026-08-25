package com.sapphire.partner.model.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Represents a partner address
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Address implements Serializable {
    
    private String id;
    
    @JsonProperty("addressType")
    private String addressType;
    
    @JsonProperty("line1")
    private String line1;
    
    @JsonProperty("line2")
    private String line2;
    
    @JsonProperty("city")
    private String city;
    
    @JsonProperty("state")
    private String state;
    
    @JsonProperty("country")
    private String country;
    
    @JsonProperty("postalCode")
    private String postalCode;
}

// Made with Bob
