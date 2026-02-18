package com.lims.limsaxon.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SAMPLE ENTITY - THE READ DATABASE MODEL
 * 
 * WHY SEPARATE FROM AGGREGATE?
 * In CQRS:
 * - WRITE side (Aggregate) = optimized for business logic
 * - READ side (Entity) = optimized for queries
 * 
 * THIS IS THE QUERY SIDE:
 * - Stored in MySQL for fast reads
 * - Updated by Event Handlers
 * - Used by GET endpoints
 * 
 * FLOW:
 * Event emitted → Event Handler → Saves/Updates this entity → MySQL
 * 
 * @Entity - JPA annotation, creates table in MySQL
 * @Table - Names the table "samples"
 * @Id - Primary key
 */
@Entity
@Table(name = "samples")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sample {
    
    @Id
    private String sampleId;
    
    private String sampleName;
    private String sampleType;
    private String status;
}
