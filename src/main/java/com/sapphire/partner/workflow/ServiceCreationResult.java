package com.sapphire.partner.workflow;

import com.sapphire.partner.model.domain.ServiceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result object returned by the service creation workflow
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCreationResult {
    private String serviceId;
    private ServiceStatus status;
    private String message;
}

// Made with Bob