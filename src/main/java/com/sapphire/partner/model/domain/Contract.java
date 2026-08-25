package com.sapphire.partner.model.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Contract information for a service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Contract {
    private String contractStart;
    private String contractEnd;
    private Double revenueShare;
    private Sla sla;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Sla {
        private String uptime;
        private String responseTime;
    }
}

// Made with Bob