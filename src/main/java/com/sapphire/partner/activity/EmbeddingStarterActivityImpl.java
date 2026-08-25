package com.sapphire.partner.activity;


import com.sapphire.partner.dto.request.CreateServiceRequest;

import com.sapphire.partner.workflow.EmbeddingWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Slf4j
@Component
@RequiredArgsConstructor
public class EmbeddingStarterActivityImpl implements EmbeddingStarterActivity {

    private final WorkflowClient client;


    @Override
    public void startEmbeddingWorkflow(String serviceId,
                                         CreateServiceRequest request) {
        EmbeddingWorkflow workflow =
                client.newWorkflowStub(
                        EmbeddingWorkflow.class,
                        WorkflowOptions.newBuilder()
                                .setTaskQueue("partner-onboarding-queue")
                                .setWorkflowId(
                                        "embedding-" + serviceId + "-" + UUID.randomUUID()
                                )
                                .build()
                );

        WorkflowClient.start(
                workflow::generateEmbeddingForService,
                serviceId,
                request
        );
    }
}

// Made with Bob
