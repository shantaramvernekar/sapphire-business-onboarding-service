package com.sapphire.partner.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Availability information for a service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Availability {
    private String country;
    private String city;
    private String platform;
}

// Made with Bob