package com.sapphire.partner.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pricing information for a service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pricing {
    private String pricingModel;
    private String currency;
    private Double amount;
    private String billingCycle;
}

// Made with Bob