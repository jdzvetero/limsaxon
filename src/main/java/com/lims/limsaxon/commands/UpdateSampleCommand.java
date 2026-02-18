package com.lims.limsaxon.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * UPDATE SAMPLE COMMAND
 * 
 * WHY: Represents intention to modify existing sample data
 * 
 * HOW IT WORKS:
 * 1. User sends PUT request with sample ID
 * 2. This command is created and sent to Axon
 * 3. Axon finds EXISTING aggregate with this ID
 * 4. Aggregate updates its state and emits SampleUpdatedEvent
 * 
 * DIFFERENCE FROM CREATE:
 * - CREATE makes a new aggregate
 * - UPDATE finds existing aggregate by ID
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSampleCommand {
    
    @TargetAggregateIdentifier
    private String sampleId;     // ID of sample to update (must exist!)
    
    private String sampleName;
    private String sampleType;
    private String status;
}
