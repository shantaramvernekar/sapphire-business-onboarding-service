package com.sapphire.partner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO representing the request payload for the embedding generation service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmbeddingRequest {

    private String model;
    private boolean normalize;
    private List<Document> documents;

    /**
     * Inner static class representing each document in the request.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Document {
        private String id;
        private Fields fields;
    }

    /**
     * Inner static class representing the fields contained within a document.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Fields {
        private String name;
        private String category;
        private String serviceType;
        private String description;

        private Map<String, String> labels;
        private List<String> tags;
        private Map<String, String> annotations;
    }
}