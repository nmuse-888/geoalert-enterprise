package com.ibm.geoalert.entity;

import com.ibm.geoalert.GeofencingEngine;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * JPA Entity for Geofence persistence
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Entity
@Table(name = "geofences", indexes = {
    @Index(name = "idx_geofence_type", columnList = "type"),
    @Index(name = "idx_geofence_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeofenceEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GeofencingEngine.GeofenceType type;

    @Column(name = "center_latitude")
    private Double centerLatitude;

    @Column(name = "center_longitude")
    private Double centerLongitude;

    @Column
    private Double radius;

    @Column(name = "vertices", columnDefinition = "TEXT")
    private String vertices; // JSON string for polygon vertices

    @Column(name = "alert_on_enter")
    private boolean alertOnEnter;

    @Column(name = "alert_on_exit")
    private boolean alertOnExit;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // JSON string for metadata

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "active")
    private boolean active = true;
}

// Made with Bob