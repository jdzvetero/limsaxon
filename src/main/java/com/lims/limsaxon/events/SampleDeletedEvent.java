package com.lims.limsaxon.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SAMPLE DELETED EVENT
 * 
 * WHY: Records that a sample was removed
 * 
 * NOTE: We only need the ID since we're deleting the entire record
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SampleDeletedEvent {
    
    private String sampleId;
}
