package com.sapphire.partner.dto.request;

import com.sapphire.partner.model.domain.Availability;
import com.sapphire.partner.model.domain.Contract;
import com.sapphire.partner.model.domain.Metadata;
import com.sapphire.partner.model.domain.Pricing;
import com.sapphire.partner.model.domain.ServiceSpec;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for creating a service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateServiceRequest {
    private String userId;
    private String partnerId;
    private ServiceSpec spec;
    private Metadata metadata;
    private List<Pricing> pricing;
    private List<Availability> availability;
    private Contract contract;
}

// Made with Bob