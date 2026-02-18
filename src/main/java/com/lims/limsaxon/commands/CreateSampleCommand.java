package com.lims.limsaxon.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**

 * HOW IT WORKS:
 * 1. Controller receives REST request
 * 2. Controller sends this command via CommandGateway
 * 3. Axon routes command to SampleAggregate
 * 4. Aggregate validates and creates event
 * 
 * @TargetAggregateIdentifier tells Axon which aggregate instance to route to
 * - For CREATE, this is the NEW sample ID we're creating
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSampleCommand {
    
    @TargetAggregateIdentifier  // Axon uses this to find the right aggregate
    private String sampleId;     // Unique identifier for this sample
    
    private String sampleName;   // e.g., "Blood Sample A1"
    private String sampleType;   // e.g., "Blood", "Urine", "Tissue"
    private String status;       // e.g., "RECEIVED", "TESTING", "COMPLETED"
}
