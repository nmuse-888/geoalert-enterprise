package com.ibm.geoalert;

import org.springframework.stereotype.Service;
import org.springframework.data.geo.Point;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.time.Instant;

/**
 * Core Geofencing Engine for GeoAlert Enterprise
 * Provides high-performance geofence detection and alert triggering
 * 
 * Features:
 * - Circular and polygon geofences
 * - Real-time boundary detection (<500ms)
 * - Concurrent processing for scalability
 * - IBM Watson AI integration ready
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Slf4j
@Service
public class GeofencingEngine {

    // In-memory cache for active geofences (Redis integration in production)
    private final Map<String, Geofence> activeGeofences = new ConcurrentHashMap<>();
    
    // Track user states to detect enter/exit events
    private final Map<String, Set<String>> userGeofenceStates = new ConcurrentHashMap<>();
    
    // Performance metrics
    private long totalChecks = 0;
    private long totalAlerts = 0;

    /**
     * Register a new geofence in the system
     * 
     * @param geofence The geofence to register
     * @return The registered geofence with assigned ID
     */
    public Geofence registerGeofence(Geofence geofence) {
        if (geofence.getId() == null) {
            geofence.setId(UUID.randomUUID().toString());
        }
        
        activeGeofences.put(geofence.getId(), geofence);
        log.info("Registered geofence: {} ({})", geofence.getName(), geofence.getId());
        
        return geofence;
    }

    /**
     * Remove a geofence from the system
     * 
     * @param geofenceId The ID of the geofence to remove
     * @return true if removed, false if not found
     */
    public boolean removeGeofence(String geofenceId) {
        Geofence removed = activeGeofences.remove(geofenceId);
        if (removed != null) {
            log.info("Removed geofence: {} ({})", removed.getName(), geofenceId);
            return true;
        }
        return false;
    }

    /**
     * Process a location update and check all geofences
     * This is the main entry point for real-time location tracking
     * 
     * @param userId The user/device identifier
     * @param location The current location
     * @return List of triggered alerts
     */
    public List<GeofenceAlert> processLocationUpdate(String userId, Location location) {
        long startTime = System.currentTimeMillis();
        List<GeofenceAlert> alerts = new ArrayList<>();
        
        // Get or create user state
        Set<String> currentGeofences = userGeofenceStates.computeIfAbsent(
            userId, k -> ConcurrentHashMap.newKeySet()
        );
        
        Set<String> newGeofences = new HashSet<>();
        
        // Check all active geofences
        for (Geofence geofence : activeGeofences.values()) {
            totalChecks++;
            
            boolean isInside = isLocationInGeofence(location, geofence);
            boolean wasInside = currentGeofences.contains(geofence.getId());
            
            if (isInside) {
                newGeofences.add(geofence.getId());
                
                // Trigger ENTER event
                if (!wasInside && geofence.isAlertOnEnter()) {
                    GeofenceAlert alert = createAlert(
                        userId, geofence, location, AlertType.ENTER
                    );
                    alerts.add(alert);
                    totalAlerts++;
                    log.info("ENTER alert: User {} entered {}", userId, geofence.getName());
                }
            } else {
                // Trigger EXIT event
                if (wasInside && geofence.isAlertOnExit()) {
                    GeofenceAlert alert = createAlert(
                        userId, geofence, location, AlertType.EXIT
                    );
                    alerts.add(alert);
                    totalAlerts++;
                    log.info("EXIT alert: User {} exited {}", userId, geofence.getName());
                }
            }
        }
        
        // Update user state
        userGeofenceStates.put(userId, newGeofences);
        
        long processingTime = System.currentTimeMillis() - startTime;
        log.debug("Processed location for user {} in {}ms, {} alerts triggered", 
                  userId, processingTime, alerts.size());
        
        return alerts;
    }

    /**
     * Check if a location is inside a geofence
     * Supports both circular and polygon geofences
     * 
     * @param location The location to check
     * @param geofence The geofence to check against
     * @return true if inside, false otherwise
     */
    private boolean isLocationInGeofence(Location location, Geofence geofence) {
        switch (geofence.getType()) {
            case CIRCLE:
                return isInCircle(location, geofence);
            case POLYGON:
                return isInPolygon(location, geofence);
            default:
                log.warn("Unknown geofence type: {}", geofence.getType());
                return false;
        }
    }

    /**
     * Check if location is inside a circular geofence
     * Uses Haversine formula for accurate distance calculation
     * 
     * @param location The location to check
     * @param geofence The circular geofence
     * @return true if inside the circle
     */
    private boolean isInCircle(Location location, Geofence geofence) {
        double distance = calculateDistance(
            location.getLatitude(), location.getLongitude(),
            geofence.getCenter().getLatitude(), geofence.getCenter().getLongitude()
        );
        
        return distance <= geofence.getRadius();
    }

    /**
     * Check if location is inside a polygon geofence
     * Uses ray-casting algorithm
     * 
     * @param location The location to check
     * @param geofence The polygon geofence
     * @return true if inside the polygon
     */
    private boolean isInPolygon(Location location, Geofence geofence) {
        List<Location> vertices = geofence.getVertices();
        if (vertices == null || vertices.size() < 3) {
            return false;
        }
        
        boolean inside = false;
        int j = vertices.size() - 1;
        
        for (int i = 0; i < vertices.size(); i++) {
            Location vi = vertices.get(i);
            Location vj = vertices.get(j);
            
            if ((vi.getLongitude() > location.getLongitude()) != 
                (vj.getLongitude() > location.getLongitude()) &&
                (location.getLatitude() < (vj.getLatitude() - vi.getLatitude()) * 
                 (location.getLongitude() - vi.getLongitude()) / 
                 (vj.getLongitude() - vi.getLongitude()) + vi.getLatitude())) {
                inside = !inside;
            }
            j = i;
        }
        
        return inside;
    }

    /**
     * Calculate distance between two points using Haversine formula
     * Returns distance in meters
     * 
     * @param lat1 Latitude of first point
     * @param lon1 Longitude of first point
     * @param lat2 Latitude of second point
     * @param lon2 Longitude of second point
     * @return Distance in meters
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS = 6371000; // meters
        
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }

    /**
     * Create a geofence alert
     * 
     * @param userId The user who triggered the alert
     * @param geofence The geofence that was triggered
     * @param location The location where the alert was triggered
     * @param type The type of alert (ENTER or EXIT)
     * @return The created alert
     */
    private GeofenceAlert createAlert(String userId, Geofence geofence, 
                                     Location location, AlertType type) {
        return GeofenceAlert.builder()
            .id(UUID.randomUUID().toString())
            .userId(userId)
            .geofenceId(geofence.getId())
            .geofenceName(geofence.getName())
            .type(type)
            .location(location)
            .timestamp(Instant.now())
            .metadata(geofence.getMetadata())
            .build();
    }

    /**
     * Get all active geofences
     * 
     * @return Collection of all active geofences
     */
    public Collection<Geofence> getAllGeofences() {
        return activeGeofences.values();
    }

    /**
     * Get a specific geofence by ID
     * 
     * @param geofenceId The geofence ID
     * @return The geofence, or null if not found
     */
    public Geofence getGeofence(String geofenceId) {
        return activeGeofences.get(geofenceId);
    }

    /**
     * Get geofences that a user is currently inside
     * 
     * @param userId The user ID
     * @return Set of geofence IDs the user is inside
     */
    public Set<String> getUserGeofences(String userId) {
        return userGeofenceStates.getOrDefault(userId, Collections.emptySet());
    }

    /**
     * Get performance metrics
     * 
     * @return Map of metric name to value
     */
    public Map<String, Object> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalChecks", totalChecks);
        metrics.put("totalAlerts", totalAlerts);
        metrics.put("activeGeofences", activeGeofences.size());
        metrics.put("trackedUsers", userGeofenceStates.size());
        metrics.put("averageAlertsPerCheck", 
                   totalChecks > 0 ? (double) totalAlerts / totalChecks : 0);
        return metrics;
    }

    /**
     * Clear all user states (useful for testing)
     */
    public void clearUserStates() {
        userGeofenceStates.clear();
        log.info("Cleared all user states");
    }

    /**
     * Geofence model class
     */
    @lombok.Data
    @lombok.Builder
    public static class Geofence {
        private String id;
        private String name;
        private String description;
        private GeofenceType type;
        private Location center;  // For circular geofences
        private double radius;    // For circular geofences (meters)
        private List<Location> vertices;  // For polygon geofences
        private boolean alertOnEnter;
        private boolean alertOnExit;
        private Map<String, Object> metadata;
        private Instant createdAt;
        private Instant updatedAt;
    }

    /**
     * Location model class
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class Location {
        private double latitude;
        private double longitude;
        private double accuracy;  // meters
        private Instant timestamp;
    }

    /**
     * Geofence alert model class
     */
    @lombok.Data
    @lombok.Builder
    public static class GeofenceAlert {
        private String id;
        private String userId;
        private String geofenceId;
        private String geofenceName;
        private AlertType type;
        private Location location;
        private Instant timestamp;
        private Map<String, Object> metadata;
    }

    /**
     * Geofence type enumeration
     */
    public enum GeofenceType {
        CIRCLE,
        POLYGON
    }

    /**
     * Alert type enumeration
     */
    public enum AlertType {
        ENTER,
        EXIT
    }
}

// Made with Bob
