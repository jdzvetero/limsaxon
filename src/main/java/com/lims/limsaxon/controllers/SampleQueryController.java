package com.lims.limsaxon.controllers;

import com.lims.limsaxon.query.entities.Sample;
import com.lims.limsaxon.query.repositories.SampleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * QUERY CONTROLLER - HANDLES READ OPERATIONS (GET)
 * 
 * WHY SEPARATE FROM COMMAND CONTROLLER?
 * CQRS Principle:
 * - Commands (writes) go through Axon → Aggregate → Events
 * - Queries (reads) go DIRECTLY to database
 * 
 * WHY DIRECT DATABASE ACCESS?
 * - Reads don't change state
 * - No need for events
 * - Faster and simpler
 * - Can optimize queries independently
 * 
 * FLOW FOR GET:
 * 1. GET request to /api/samples
 * 2. Controller calls repository
 * 3. Repository queries MySQL directly
 * 4. Return results
 * 
 * COMPARISON:
 * Write: Controller → CommandGateway → Aggregate → Event → Database
 * Read:  Controller → Repository → Database (direct!)
 */
@RestController
@RequestMapping("/api/samples")
@RequiredArgsConstructor
@Slf4j
public class SampleQueryController {
    
    // Direct access to database via repository
    private final SampleRepository sampleRepository;
    
    /**
     * GET ALL SAMPLES
     * 
     * Endpoint: GET /api/samples
     * Returns: List of all samples
     * 
     * WHY NO AXON HERE?
     * - Reading doesn't change state
     * - No commands or events needed
     * - Direct database query is efficient
     */
    @GetMapping
    public ResponseEntity<List<Sample>> getAllSamples() {
        log.info("Fetching all samples");
        
        List<Sample> samples = sampleRepository.findAll();
        
        log.info("Found {} samples", samples.size());
        return ResponseEntity.ok(samples);
    }
    
    /**
     * GET SAMPLE BY ID
     * 
     * Endpoint: GET /api/samples/{id}
     * Returns: Single sample or 404 if not found
     */
    @GetMapping("/{sampleId}")
    public ResponseEntity<Sample> getSampleById(@PathVariable String sampleId) {
        log.info("Fetching sample: {}", sampleId);
        
        return sampleRepository.findById(sampleId)
            .map(sample -> {
                log.info("Sample found: {}", sampleId);
                return ResponseEntity.ok(sample);
            })
            .orElseGet(() -> {
                log.warn("Sample not found: {}", sampleId);
                return ResponseEntity.notFound().build();
            });
    }
}
