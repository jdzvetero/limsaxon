package com.lims.limsaxon.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SAMPLE CREATED EVENT
 * 
 * WHY: Events represent FACTS - things that happened in the past
 * 
 * COMMAND vs EVENT:
 * - Command: "Please create a sample" (request, can be rejected)
 * - Event: "Sample was created" (fact, already happened)
 * 
 * HOW IT WORKS:
 * 1. Aggregate receives CreateSampleCommand
 * 2. Aggregate validates (business rules)
 * 3. Aggregate applies THIS EVENT using AggregateLifecycle.apply()
 * 4. Event is stored in Event Store (history)
 * 5. Event handlers react to update read database
 * 
 * WHY EVENTS ARE IMPORTANT:
 * - Complete audit trail
 * - Can rebuild state from events
 * - Multiple handlers can react differently
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SampleCreatedEvent {
    
    private String sampleId;
    private String sampleName;
    private String sampleType;
    private String status;
}
