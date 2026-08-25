package com.sapphire.partner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO representing the response from the embedding generation service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmbeddingResponse {

    private String model;
    private Integer dimension;
    private Boolean normalized;
    private List<DataEntry> data;

    /**
     * Inner static class representing each embedding entry.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataEntry {
        private String id;
        private List<Double> embedding;
    }
}