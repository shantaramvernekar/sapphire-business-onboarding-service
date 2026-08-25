package com.sapphire.partner.workflow;

import com.sapphire.partner.model.domain.PartnerStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Result object returned by the partner creation workflow
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCreationResult implements Serializable {
    
    /**
     * The ID of the created partner
     */
    private String partnerId;
    
    /**
     * The final status of the partner
     */
    private PartnerStatus status;
    
    /**
     * Additional message or notes
     */
    private String message;
}

// Made with Bob
