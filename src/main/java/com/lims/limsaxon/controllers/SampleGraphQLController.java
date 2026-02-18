package com.lims.limsaxon.controllers;

import com.lims.limsaxon.commands.CreateSampleCommand;
import com.lims.limsaxon.commands.DeleteSampleCommand;
import com.lims.limsaxon.commands.UpdateSampleCommand;
import com.lims.limsaxon.query.entities.Sample;
import com.lims.limsaxon.query.repositories.SampleRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * GRAPHQL CONTROLLER
 * 
 * WHY GRAPHQL?
 * - Clients can request exact fields they need
 * - Single endpoint for all operations
 * - Strongly typed schema
 * - Better for complex queries
 * 
 * HOW IT DIFFERS FROM REST:
 * REST: Multiple endpoints (GET /samples, POST /samples, etc.)
 * GraphQL: One endpoint, operation defined in query
 * 
 * EXAMPLE GRAPHQL QUERY:
 * query {
 *   getAllSamples {
 *     sampleId
 *     sampleName
 *   }
 * }
 * 
 * CLIENT ONLY GETS sampleId and sampleName (not status, type)
 * 
 * @QueryMapping - Maps to Query type in schema
 * @MutationMapping - Maps to Mutation type in schema
 * @Argument - Maps to query/mutation arguments
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class SampleGraphQLController {
    
    private final SampleRepository sampleRepository;
    private final CommandGateway commandGateway;
    
    /**
     * GRAPHQL QUERY: Get All Samples
     * 
     * GraphQL Query:
     * query {
     *   getAllSamples {
     *     sampleId
     *     sampleName
     *     sampleType
     *     status
     *   }
     * }
     */
    @QueryMapping
    public List<Sample> getAllSamples() {
        log.info("GraphQL: Fetching all samples");
        return sampleRepository.findAll();
    }
    
    /**
     * GRAPHQL QUERY: Get Sample By ID
     * 
     * GraphQL Query:
     * query {
     *   getSampleById(sampleId: "123-456") {
     *     sampleName
     *     status
     *   }
     * }
     */
    @QueryMapping
    public Sample getSampleById(@Argument String sampleId) {
        log.info("GraphQL: Fetching sample {}", sampleId);
        return sampleRepository.findById(sampleId).orElse(null);
    }
    
    /**
     * GRAPHQL MUTATION: Create Sample
     * 
     * GraphQL Mutation:
     * mutation {
     *   createSample(input: {
     *     sampleName: "Blood A1"
     *     sampleType: "Blood"
     *     status: "RECEIVED"
     *   })
     * }
     * 
     * Returns: The new sample ID
     */
    @MutationMapping
    public CompletableFuture<String> createSample(@Argument CreateSampleInput input) {
        log.info("GraphQL: Creating sample {}", input.getSampleName());
        
        String sampleId = UUID.randomUUID().toString();
        
        CreateSampleCommand command = new CreateSampleCommand(
            sampleId,
            input.getSampleName(),
            input.getSampleType(),
            input.getStatus()
        );
        
        return commandGateway.send(command)
            .thenApply(result -> {
                log.info("Sample created via GraphQL: {}", sampleId);
                return sampleId;
            });
    }
    
    /**
     * GRAPHQL MUTATION: Update Sample
     * 
     * GraphQL Mutation:
     * mutation {
     *   updateSample(
     *     sampleId: "123-456"
     *     input: {
     *       sampleName: "Updated Name"
     *       sampleType: "Blood"
     *       status: "TESTING"
     *     }
     *   )
     * }
     */
    @MutationMapping
    public CompletableFuture<String> updateSample(
            @Argument String sampleId,
            @Argument UpdateSampleInput input) {
        
        log.info("GraphQL: Updating sample {}", sampleId);
        
        UpdateSampleCommand command = new UpdateSampleCommand(
            sampleId,
            input.getSampleName(),
            input.getSampleType(),
            input.getStatus()
        );
        
        return commandGateway.send(command)
            .thenApply(result -> "Sample updated successfully");
    }
    
    /**
     * GRAPHQL MUTATION: Delete Sample
     * 
     * GraphQL Mutation:
     * mutation {
     *   deleteSample(sampleId: "123-456")
     * }
     */
    @MutationMapping
    public CompletableFuture<String> deleteSample(@Argument String sampleId) {
        log.info("GraphQL: Deleting sample {}", sampleId);
        
        DeleteSampleCommand command = new DeleteSampleCommand(sampleId);
        
        return commandGateway.send(command)
            .thenApply(result -> "Sample deleted successfully");
    }
    
    // INPUT CLASSES for GraphQL
    // These map to input types in schema.graphqls
    
    @Data
    public static class CreateSampleInput {
        private String sampleName;
        private String sampleType;
        private String status;
    }
    
    @Data
    public static class UpdateSampleInput {
        private String sampleName;
        private String sampleType;
        private String status;
    }
}
