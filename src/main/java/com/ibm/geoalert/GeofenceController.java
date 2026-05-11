package com.ibm.geoalert;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * REST API Controller for Geofence Management
 * Provides endpoints for CRUD operations on geofences and location tracking
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Geofence Management", description = "APIs for managing geofences and location tracking")
public class GeofenceController {

    @Autowired
    private GeofencingEngine geofencingEngine;

    /**
     * Create a new geofence
     * 
     * POST /api/v1/geofences
     */
    @PostMapping("/geofences")
    @Operation(summary = "Create a new geofence", description = "Register a new geofence in the system")
    public ResponseEntity<GeofencingEngine.Geofence> createGeofence(
            @RequestBody GeofencingEngine.Geofence geofence) {
        
        log.info("Creating new geofence: {}", geofence.getName());
        GeofencingEngine.Geofence created = geofencingEngine.registerGeofence(geofence);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get all geofences
     * 
     * GET /api/v1/geofences
     */
    @GetMapping("/geofences")
    @Operation(summary = "Get all geofences", description = "Retrieve all active geofences")
    public ResponseEntity<Collection<GeofencingEngine.Geofence>> getAllGeofences() {
        Collection<GeofencingEngine.Geofence> geofences = geofencingEngine.getAllGeofences();
        return ResponseEntity.ok(geofences);
    }

    /**
     * Get a specific geofence by ID
     * 
     * GET /api/v1/geofences/{id}
     */
    @GetMapping("/geofences/{id}")
    @Operation(summary = "Get geofence by ID", description = "Retrieve a specific geofence")
    public ResponseEntity<GeofencingEngine.Geofence> getGeofence(@PathVariable String id) {
        GeofencingEngine.Geofence geofence = geofencingEngine.getGeofence(id);
        if (geofence == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(geofence);
    }

    /**
     * Delete a geofence
     * 
     * DELETE /api/v1/geofences/{id}
     */
    @DeleteMapping("/geofences/{id}")
    @Operation(summary = "Delete geofence", description = "Remove a geofence from the system")
    public ResponseEntity<Void> deleteGeofence(@PathVariable String id) {
        boolean deleted = geofencingEngine.removeGeofence(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Update location and check geofences
     * 
     * POST /api/v1/locations
     */
    @PostMapping("/locations")
    @Operation(summary = "Update location", description = "Process a location update and check all geofences")
    public ResponseEntity<LocationUpdateResponse> updateLocation(
            @RequestBody LocationUpdateRequest request) {
        
        log.debug("Processing location update for user: {}", request.getUserId());
        
        List<GeofencingEngine.GeofenceAlert> alerts = geofencingEngine.processLocationUpdate(
            request.getUserId(),
            request.getLocation()
        );
        
        LocationUpdateResponse response = LocationUpdateResponse.builder()
            .userId(request.getUserId())
            .location(request.getLocation())
            .alertsTriggered(alerts.size())
            .alerts(alerts)
            .timestamp(java.time.Instant.now())
            .build();
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get geofences a user is currently inside
     * 
     * GET /api/v1/users/{userId}/geofences
     */
    @GetMapping("/users/{userId}/geofences")
    @Operation(summary = "Get user's current geofences", 
               description = "Retrieve geofences the user is currently inside")
    public ResponseEntity<Set<String>> getUserGeofences(@PathVariable String userId) {
        Set<String> geofences = geofencingEngine.getUserGeofences(userId);
        return ResponseEntity.ok(geofences);
    }

    /**
     * Get system metrics
     * 
     * GET /api/v1/metrics
     */
    @GetMapping("/metrics")
    @Operation(summary = "Get system metrics", description = "Retrieve performance and usage metrics")
    public ResponseEntity<Map<String, Object>> getMetrics() {
        Map<String, Object> metrics = geofencingEngine.getMetrics();
        return ResponseEntity.ok(metrics);
    }

    /**
     * Health check endpoint
     * 
     * GET /api/v1/health
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the service is running")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "GeoAlert Enterprise");
        health.put("version", "1.0.0");
        health.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(health);
    }

    /**
     * Location update request model
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class LocationUpdateRequest {
        private String userId;
        private GeofencingEngine.Location location;
    }

    /**
     * Location update response model
     */
    @lombok.Data
    @lombok.Builder
    public static class LocationUpdateResponse {
        private String userId;
        private GeofencingEngine.Location location;
        private int alertsTriggered;
        private List<GeofencingEngine.GeofenceAlert> alerts;
        private java.time.Instant timestamp;
    }
}

// Made with Bob
