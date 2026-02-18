package com.lims.limsaxon.query.repositories;

import com.lims.limsaxon.query.entities.Sample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * SAMPLE REPOSITORY - DATABASE ACCESS LAYER
 * 
 * WHY: Spring Data JPA provides automatic CRUD operations
 * 
 * WHAT WE GET FOR FREE:
 * - findAll() - get all samples
 * - findById(id) - get one sample
 * - save(sample) - insert or update
 * - deleteById(id) - delete sample
 * 
 * HOW IT WORKS:
 * Spring generates implementation at runtime based on JpaRepository<Sample, String>
 * - Sample = entity type
 * - String = ID type (sampleId is String)
 * 
 * USED BY:
 * - Event Handlers (to save to database)
 * - Query Controllers (to read from database)
 */
@Repository
public interface SampleRepository extends JpaRepository<Sample, String> {
    // Spring Data JPA provides all basic methods automatically
    // We can add custom queries here if needed, e.g.:
    // List<Sample> findBySampleType(String sampleType);
}
