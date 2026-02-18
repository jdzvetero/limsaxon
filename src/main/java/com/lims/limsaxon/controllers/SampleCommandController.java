package com.lims.limsaxon.controllers;

import com.lims.limsaxon.commands.CreateSampleCommand;
import com.lims.limsaxon.commands.DeleteSampleCommand;
import com.lims.limsaxon.commands.UpdateSampleCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * COMMAND CONTROLLER - HANDLES WRITE OPERATIONS (CREATE, UPDATE, DELETE)
 * 
 * WHY SEPARATE CONTROLLERS?
 * In CQRS:
 * - CommandController = writes (this file)
 * - QueryController = reads (separate file)
 * 
 * WHAT IS CommandGateway?
 * - Axon's way to send commands
 * - Automatically routes commands to correct aggregate
 * - Returns result asynchronously
 * 
 * FLOW FOR CREATE:
 * 1. POST request to /api/samples
 * 2. Controller creates CreateSampleCommand
 * 3. CommandGateway sends command to Axon
 * 4. Axon routes to SampleAggregate
 * 5. Aggregate validates and emits event
 * 6. Event handler saves to database
 * 7. Response returns to user
 * 
 * @RestController - Makes this a REST API controller
 * @RequestMapping - Base URL path
 * @RequiredArgsConstructor - Lombok creates constructor
 */
@RestController
@RequestMapping("/api/samples")
@RequiredArgsConstructor
@Slf4j
public class SampleCommandController {
    
    // CommandGateway is injected by Axon Framework
    private final CommandGateway commandGateway;
    
    /**
     * CREATE SAMPLE
     * 
     * Endpoint: POST /api/samples
     * Body: { "sampleName": "Blood A1", "sampleType": "Blood", "status": "RECEIVED" }
     * 
     * WHAT HAPPENS:
     * 1. Request arrives with sample data
     * 2. We generate unique ID (UUID)
     * 3. Create command object
     * 4. Send via commandGateway
     * 5. Return ID to user
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<String>> createSample(
            @RequestBody CreateSampleRequest request) {
        
        log.info("Creating new sample: {}", request.getSampleName());
        
        // Generate unique ID for new sample
        String sampleId = UUID.randomUUID().toString();
        
        // Create command
        CreateSampleCommand command = new CreateSampleCommand(
            sampleId,
            request.getSampleName(),
            request.getSampleType(),
            request.getStatus()
        );
        
        // Send command to Axon
        // sendAndWait() returns CompletableFuture
        return commandGateway.send(command)
            .thenApply(result -> {
                log.info("Sample created successfully: {}", sampleId);
                return ResponseEntity.status(HttpStatus.CREATED).body(sampleId);
            })
            .exceptionally(ex -> {
                log.error("Error creating sample", ex);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + ex.getMessage());
            });
    }
    
    /**
     * UPDATE SAMPLE
     * 
     * Endpoint: PUT /api/samples/{id}
     * Body: { "sampleName": "Updated Name", "sampleType": "Blood", "status": "TESTING" }
     * 
     * WHAT HAPPENS:
     * 1. Request with sample ID in URL
     * 2. Create UpdateSampleCommand
     * 3. Axon finds existing aggregate
     * 4. Aggregate updates and emits event
     * 5. Event handler updates database
     */
    @PutMapping("/{sampleId}")
    public CompletableFuture<ResponseEntity<String>> updateSample(
            @PathVariable String sampleId,
            @RequestBody UpdateSampleRequest request) {
        
        log.info("Updating sample: {}", sampleId);
        
        // Create command
        UpdateSampleCommand command = new UpdateSampleCommand(
            sampleId,
            request.getSampleName(),
            request.getSampleType(),
            request.getStatus()
        );
        
        // Send command
        return commandGateway.send(command)
            .thenApply(result -> {
                log.info("Sample updated successfully: {}", sampleId);
                return ResponseEntity.ok("Sample updated successfully");
            })
            .exceptionally(ex -> {
                log.error("Error updating sample", ex);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + ex.getMessage());
            });
    }
    
    /**
     * DELETE SAMPLE
     * 
     * Endpoint: DELETE /api/samples/{id}
     * 
     * WHAT HAPPENS:
     * 1. Request with sample ID
     * 2. Create DeleteSampleCommand
     * 3. Aggregate marks for deletion
     * 4. Event handler removes from database
     */
    @DeleteMapping("/{sampleId}")
    public CompletableFuture<ResponseEntity<String>> deleteSample(@PathVariable String sampleId) {
        
        log.info("Deleting sample: {}", sampleId);
        
        // Create command
        DeleteSampleCommand command = new DeleteSampleCommand(sampleId);
        
        // Send command
        return commandGateway.send(command)
            .thenApply(result -> {
                log.info("Sample deleted successfully: {}", sampleId);
                return ResponseEntity.ok("Sample deleted successfully");
            })
            .exceptionally(ex -> {
                log.error("Error deleting sample", ex);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + ex.getMessage());
            });
    }
    
    // REQUEST DTOs (Data Transfer Objects)
    // These define the JSON structure for requests
    
    @lombok.Data
    public static class CreateSampleRequest {
        private String sampleName;
        private String sampleType;
        private String status;
    }
    
    @lombok.Data
    public static class UpdateSampleRequest {
        private String sampleName;
        private String sampleType;
        private String status;
    }
}
