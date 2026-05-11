package com.ibm.geoalert.repository;

import com.ibm.geoalert.entity.GeofenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Geofence persistence operations
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Repository
public interface GeofenceRepository extends JpaRepository<GeofenceEntity, String> {

    /**
     * Find all active geofences
     */
    List<GeofenceEntity> findByActiveTrue();

    /**
     * Find geofences by type
     */
    List<GeofenceEntity> findByTypeAndActiveTrue(String type);

    /**
     * Count active geofences
     */
    @Query("SELECT COUNT(g) FROM GeofenceEntity g WHERE g.active = true")
    long countActiveGeofences();
}

// Made with Bob