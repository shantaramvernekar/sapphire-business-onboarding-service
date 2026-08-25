package com.sapphire.partner.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Service domain model
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Service {
    private String serviceId;
    private String partnerId;
    private String userId;
    private ServiceSpec spec;
    private Metadata metadata;
    private List<Pricing> pricing;
    private List<Availability> availability;
    private Contract contract;
    private ServiceStatus status;
}

// Made with Bob