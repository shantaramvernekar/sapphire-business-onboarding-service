package com.sapphire.partner.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Service specification details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceSpec {
    private String serviceCode;
    private String name;
    private String category;
    private String serviceType;
    private String description;
}

// Made with Bob