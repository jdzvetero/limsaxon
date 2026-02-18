package com.lims.limsaxon.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * DELETE SAMPLE COMMAND
 * 
 * WHY: Represents intention to remove a sample
 * 
 * HOW IT WORKS:
 * 1. User sends DELETE request with sample ID
 * 2. This command routes to existing aggregate
 * 3. Aggregate marks itself for deletion
 * 4. SampleDeletedEvent is emitted
 * 5. Event handler removes from database
 * 
 * NOTE: Only needs ID since we're deleting the whole sample
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteSampleCommand {
    
    @TargetAggregateIdentifier
    private String sampleId;
}
