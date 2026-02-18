package com.lims.limsaxon.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SAMPLE UPDATED EVENT
 * 
 * WHY: Records that a sample's data was changed
 * 
 * HOW IT FLOWS:
 * UpdateSampleCommand → Aggregate validates → SampleUpdatedEvent emitted
 * → Event Handler updates MySQL database
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SampleUpdatedEvent {
    
    private String sampleId;
    private String sampleName;
    private String sampleType;
    private String status;
}
