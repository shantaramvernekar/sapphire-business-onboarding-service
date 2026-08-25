package com.sapphire.partner.config;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Temporal client
 */
@Slf4j
@Configuration
public class TemporalConfig {
    
    @Value("${temporal.server.host}")
    private String temporalHost;
    
    @Value("${temporal.server.port}")
    private int temporalPort;
    
    @Value("${temporal.namespace}")
    private String namespace;
    
    /**
     * Creates WorkflowServiceStubs for connecting to Temporal server
     */
    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        log.info("Connecting to Temporal server at {}:{}", temporalHost, temporalPort);
        
        WorkflowServiceStubsOptions options = WorkflowServiceStubsOptions.newBuilder()
            .setTarget(temporalHost + ":" + temporalPort)
            .build();
        
        return WorkflowServiceStubs.newServiceStubs(options);
    }
    
    /**
     * Creates WorkflowClient for interacting with workflows
     */
    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs serviceStubs) {
        log.info("Creating Temporal WorkflowClient for namespace: {}", namespace);
        
        WorkflowClientOptions options = WorkflowClientOptions.newBuilder()
            .setNamespace(namespace)
            .build();
        
        return WorkflowClient.newInstance(serviceStubs, options);
    }
}

// Made with Bob
