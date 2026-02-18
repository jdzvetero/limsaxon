package com.lims.limsaxon.aggregates;

import com.lims.limsaxon.commands.CreateSampleCommand;
import com.lims.limsaxon.commands.DeleteSampleCommand;
import com.lims.limsaxon.commands.UpdateSampleCommand;
import com.lims.limsaxon.events.SampleCreatedEvent;
import com.lims.limsaxon.events.SampleDeletedEvent;
import com.lims.limsaxon.events.SampleUpdatedEvent;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * SAMPLE AGGREGATE - THE BRAIN OF OUR SYSTEM
 * 
 * WHAT IS AN AGGREGATE?
 * - Holds business logic and rules
 * - Maintains current state of ONE sample
 * - Decides if commands are valid
 * - Emits events when state changes
 * 
 * WHY AGGREGATE?
 * - Ensures business rules are followed
 * - Protects data consistency
 * - Single source of truth for one sample
 * 
 * HOW IT WORKS:
 * 1. @CommandHandler methods receive commands
 * 2. Validate business rules
 * 3. If valid, apply() an event
 * 4. @EventSourcingHandler updates internal state
 * 
 * KEY AXON ANNOTATIONS:
 * @Aggregate - Tells Axon this is an aggregate
 * @AggregateIdentifier - The unique ID for this aggregate instance
 * @CommandHandler - Method that handles a command
 * @EventSourcingHandler - Method that updates state from event
 */
@Aggregate
@NoArgsConstructor  // Axon needs no-arg constructor
public class SampleAggregate {
    
    @AggregateIdentifier  // This makes sampleId the unique identifier
    private String sampleId;
    
    // These fields represent the CURRENT STATE of this sample
    private String sampleName;
    private String sampleType;
    private String status;
    

    @CommandHandler
    public SampleAggregate(CreateSampleCommand command) {
        // BUSINESS RULE VALIDATION
        if (command.getSampleName() == null || command.getSampleName().trim().isEmpty()) {
            throw new IllegalArgumentException("Sample name cannot be empty");
        }
        
        // APPLY THE EVENT
        // apply() does 2 things:
        // 1. Stores event in event store (permanent record)
        // 2. Calls our @EventSourcingHandler below to update state
        AggregateLifecycle.apply(new SampleCreatedEvent(
            command.getSampleId(),
            command.getSampleName(),
            command.getSampleType(),
            command.getStatus()
        ));
    }
    
    /**
     * COMMAND HANDLER: UPDATE
     * 
     * This method is called on EXISTING aggregate instance
     * 
     * FLOW:
     * 1. Axon finds aggregate with matching sampleId
     * 2. This method runs on that instance
     * 3. We validate
     * 4. We apply update event
     */
    @CommandHandler
    public void handle(UpdateSampleCommand command) {
        // VALIDATION
        if (command.getSampleName() == null || command.getSampleName().trim().isEmpty()) {
            throw new IllegalArgumentException("Sample name cannot be empty");
        }
        
        // APPLY UPDATE EVENT
        AggregateLifecycle.apply(new SampleUpdatedEvent(
            command.getSampleId(),
            command.getSampleName(),
            command.getSampleType(),
            command.getStatus()
        ));
    }
    
    /**
     * COMMAND HANDLER: DELETE
     * 
     * Marks aggregate for deletion
     */
    @CommandHandler
    public void handle(DeleteSampleCommand command) {
        // APPLY DELETE EVENT
        AggregateLifecycle.apply(new SampleDeletedEvent(command.getSampleId()));
    }
    
    /**
     * EVENT SOURCING HANDLER: CREATED
     * 
     * This updates the aggregate's internal state AFTER event is applied
     * 
     * WHY SEPARATE FROM COMMAND HANDLER?
     * - Event sourcing: state comes from replaying events
     * - When system restarts, Axon replays all events
     * - These handlers rebuild the state
     * 
     * IMPORTANT: NO business logic here, just state updates!
     */
    @EventSourcingHandler
    public void on(SampleCreatedEvent event) {
        this.sampleId = event.getSampleId();
        this.sampleName = event.getSampleName();
        this.sampleType = event.getSampleType();
        this.status = event.getStatus();
    }
    
    /**
     * EVENT SOURCING HANDLER: UPDATED
     * 
     * Updates state when sample is updated
     */
    @EventSourcingHandler
    public void on(SampleUpdatedEvent event) {
        this.sampleName = event.getSampleName();
        this.sampleType = event.getSampleType();
        this.status = event.getStatus();
    }
    
    /**
     * EVENT SOURCING HANDLER: DELETED
     * 
     * Handles deletion (state becomes "deleted")
     */
    @EventSourcingHandler
    public void on(SampleDeletedEvent event) {
        // Mark as deleted - Axon will handle cleanup
        // In production, you might use AggregateLifecycle.markDeleted()
    }
}
