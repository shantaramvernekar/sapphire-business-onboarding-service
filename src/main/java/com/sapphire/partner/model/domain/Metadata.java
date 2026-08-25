package com.sapphire.partner.model.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Represents metadata for a partner including labels, annotations, tags, and links
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Metadata implements Serializable {
    
    @JsonProperty("labels")
    private Map<String, String> labels;
    
    @JsonProperty("annotations")
    private Map<String, String> annotations;
    
    @JsonProperty("tags")
    private List<String> tags;
    
    @JsonProperty("links")
    private List<Link> links;
    
    /**
     * Represents a link with relation and href
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Link implements Serializable {
        
        @JsonProperty("rel")
        private String rel;
        
        @JsonProperty("href")
        private String href;
    }
}

// Made with Bob
