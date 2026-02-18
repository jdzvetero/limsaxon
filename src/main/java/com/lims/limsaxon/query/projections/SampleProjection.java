package com.lims.limsaxon.query.projections;

import com.lims.limsaxon.events.SampleCreatedEvent;
import com.lims.limsaxon.events.SampleDeletedEvent;
import com.lims.limsaxon.events.SampleUpdatedEvent;
import com.lims.limsaxon.query.entities.Sample;
import com.lims.limsaxon.query.repositories.SampleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * SAMPLE PROJECTION - EVENT HANDLER FOR QUERY SIDE
 * 
 * WHAT IS A PROJECTION?
 * - Listens to events from the write side
 * - Updates the read database (MySQL)
 * - Creates the "view" of data for queries
 * 
 * WHY "PROJECTION"?
 * - Projects events into database tables
 * - Like projecting a movie onto a screen
 * - Events are the source, database is the projection
 * 
 * HOW IT WORKS:
 * 1. Aggregate emits event (e.g., SampleCreatedEvent)
 * 2. Axon publishes event to all @EventHandler methods
 * 3. This class catches the event
 * 4. We save/update/delete in MySQL
 * 
 * CRITICAL UNDERSTANDING:
 * - Aggregate = writes to event store (history)
 * - Projection = writes to MySQL (current state for queries)
 * - They are SEPARATE databases!
 * 
 * @EventHandler - Axon calls this when event is published
 * @Component - Spring manages this as a bean
 * @RequiredArgsConstructor - Lombok creates constructor for final fields
 */
@Component
@RequiredArgsConstructor  // Creates constructor for sampleRepository
@Slf4j  // Lombok adds logger
public class SampleProjection {
    
    private final SampleRepository sampleRepository;
    
    /**
     * EVENT HANDLER: SAMPLE CREATED
     * 
     * When SampleCreatedEvent is published, this method runs
     * 
     * FLOW:
     * 1. Aggregate applies SampleCreatedEvent
     * 2. Axon publishes event
     * 3. This handler catches it
     * 4. We create Sample entity
     * 5. Save to MySQL database
     * 
     * NOW: Sample exists in read database for GET queries!
     */
    @EventHandler
    public void on(SampleCreatedEvent event) {
        log.info("Handling SampleCreatedEvent for sampleId: {}", event.getSampleId());
        
        // Create entity from event data
        Sample sample = new Sample(
            event.getSampleId(),
            event.getSampleName(),
            event.getSampleType(),
            event.getStatus()
        );
        
        // Save to MySQL
        sampleRepository.save(sample);
        
        log.info("Sample saved to database: {}", sample.getSampleId());
    }

    @EventHandler
    public void on(SampleUpdatedEvent event) {
        log.info("Handling SampleUpdatedEvent for sampleId: {}", event.getSampleId());
        
        // Find existing sample
        Sample sample = sampleRepository.findById(event.getSampleId())
            .orElseThrow(() -> new RuntimeException("Sample not found: " + event.getSampleId()));
        
        // Update fields
        sample.setSampleName(event.getSampleName());
        sample.setSampleType(event.getSampleType());
        sample.setStatus(event.getStatus());
        
        // Save updated sample
        sampleRepository.save(sample);
        
        log.info("Sample updated in database: {}", sample.getSampleId());
    }
    

    @EventHandler
    public void on(SampleDeletedEvent event) {
        log.info("Handling SampleDeletedEvent for sampleId: {}", event.getSampleId());
        
        // Delete from MySQL
        sampleRepository.deleteById(event.getSampleId());
        
        log.info("Sample deleted from database: {}", event.getSampleId());
    }
}
