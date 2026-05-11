package com.ibm.geoalert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GeofencingEngine
 * Tests core geofencing logic and alert generation
 */
@DisplayName("GeofencingEngine Tests")
class GeofencingEngineTest {

    private GeofencingEngine engine;
    private GeofencingEngine.Geofence testGeofence;

    @BeforeEach
    void setUp() {
        engine = new GeofencingEngine();
        
        // Create a test geofence (circular, 100m radius around Times Square)
        testGeofence = new GeofencingEngine.Geofence(
            "test-geofence-1",
            "Times Square Test Zone",
            GeofencingEngine.GeofenceType.CIRCULAR,
            new GeofencingEngine.Location(40.758896, -73.985130, 10.0),
            100.0,
            null
        );
        
        engine.addGeofence(testGeofence);
    }

    @Test
    @DisplayName("Should detect entry into circular geofence")
    void testCircularGeofenceEntry() {
        // Location inside the geofence (50m from center)
        GeofencingEngine.Location insideLocation = 
            new GeofencingEngine.Location(40.759346, -73.985130, 10.0);
        
        List<GeofencingEngine.GeofenceAlert> alerts = 
            engine.checkLocation("user-123", insideLocation);
        
        assertNotNull(alerts);
        assertEquals(1, alerts.size());
        
        GeofencingEngine.GeofenceAlert alert = alerts.get(0);
        assertEquals(GeofencingEngine.AlertType.ENTER, alert.getType());
        assertEquals("user-123", alert.getUserId());
        assertEquals("test-geofence-1", alert.getGeofenceId());
        assertEquals("Times Square Test Zone", alert.getGeofenceName());
    }

    @Test
    @DisplayName("Should detect exit from circular geofence")
    void testCircularGeofenceExit() {
        // First, enter the geofence
        GeofencingEngine.Location insideLocation = 
            new GeofencingEngine.Location(40.759346, -73.985130, 10.0);
        engine.checkLocation("user-123", insideLocation);
        
        // Then exit the geofence (200m from center)
        GeofencingEngine.Location outsideLocation = 
            new GeofencingEngine.Location(40.760796, -73.985130, 10.0);
        
        List<GeofencingEngine.GeofenceAlert> alerts = 
            engine.checkLocation("user-123", outsideLocation);
        
        assertNotNull(alerts);
        assertEquals(1, alerts.size());
        
        GeofencingEngine.GeofenceAlert alert = alerts.get(0);
        assertEquals(GeofencingEngine.AlertType.EXIT, alert.getType());
        assertEquals("user-123", alert.getUserId());
    }

    @Test
    @DisplayName("Should not generate duplicate entry alerts")
    void testNoDuplicateEntryAlerts() {
        GeofencingEngine.Location insideLocation = 
            new GeofencingEngine.Location(40.759346, -73.985130, 10.0);
        
        // First check - should generate alert
        List<GeofencingEngine.GeofenceAlert> firstAlerts = 
            engine.checkLocation("user-123", insideLocation);
        assertEquals(1, firstAlerts.size());
        
        // Second check at same location - should not generate alert
        List<GeofencingEngine.GeofenceAlert> secondAlerts = 
            engine.checkLocation("user-123", insideLocation);
        assertTrue(secondAlerts.isEmpty());
    }

    @Test
    @DisplayName("Should handle multiple geofences")
    void testMultipleGeofences() {
        // Add second geofence
        GeofencingEngine.Geofence secondGeofence = new GeofencingEngine.Geofence(
            "test-geofence-2",
            "Bryant Park Zone",
            GeofencingEngine.GeofenceType.CIRCULAR,
            new GeofencingEngine.Location(40.753597, -73.983233, 10.0),
            100.0,
            null
        );
        engine.addGeofence(secondGeofence);
        
        // Location inside first geofence only
        GeofencingEngine.Location location1 = 
            new GeofencingEngine.Location(40.759346, -73.985130, 10.0);
        
        List<GeofencingEngine.GeofenceAlert> alerts1 = 
            engine.checkLocation("user-123", location1);
        assertEquals(1, alerts1.size());
        assertEquals("test-geofence-1", alerts1.get(0).getGeofenceId());
        
        // Location inside second geofence only
        GeofencingEngine.Location location2 = 
            new GeofencingEngine.Location(40.754047, -73.983233, 10.0);
        
        List<GeofencingEngine.GeofenceAlert> alerts2 = 
            engine.checkLocation("user-456", location2);
        assertEquals(1, alerts2.size());
        assertEquals("test-geofence-2", alerts2.get(0).getGeofenceId());
    }

    @Test
    @DisplayName("Should calculate distance correctly")
    void testDistanceCalculation() {
        GeofencingEngine.Location loc1 = 
            new GeofencingEngine.Location(40.758896, -73.985130, 10.0);
        GeofencingEngine.Location loc2 = 
            new GeofencingEngine.Location(40.759346, -73.985130, 10.0);
        
        double distance = engine.calculateDistance(loc1, loc2);
        
        // Distance should be approximately 50 meters
        assertTrue(distance > 45 && distance < 55, 
                  "Distance should be ~50m, but was " + distance);
    }

    @Test
    @DisplayName("Should handle location outside all geofences")
    void testLocationOutsideAllGeofences() {
        // Location far from any geofence (Central Park)
        GeofencingEngine.Location farLocation = 
            new GeofencingEngine.Location(40.785091, -73.968285, 10.0);
        
        List<GeofencingEngine.GeofenceAlert> alerts = 
            engine.checkLocation("user-123", farLocation);
        
        assertTrue(alerts.isEmpty());
    }

    @Test
    @DisplayName("Should track multiple users independently")
    void testMultipleUsersIndependently() {
        GeofencingEngine.Location insideLocation = 
            new GeofencingEngine.Location(40.759346, -73.985130, 10.0);
        
        // User 1 enters
        List<GeofencingEngine.GeofenceAlert> alerts1 = 
            engine.checkLocation("user-1", insideLocation);
        assertEquals(1, alerts1.size());
        
        // User 2 enters (should also get alert)
        List<GeofencingEngine.GeofenceAlert> alerts2 = 
            engine.checkLocation("user-2", insideLocation);
        assertEquals(1, alerts2.size());
        
        // User 1 checks again (no alert)
        List<GeofencingEngine.GeofenceAlert> alerts3 = 
            engine.checkLocation("user-1", insideLocation);
        assertTrue(alerts3.isEmpty());
    }

    @Test
    @DisplayName("Should remove geofence successfully")
    void testRemoveGeofence() {
        assertTrue(engine.removeGeofence("test-geofence-1"));
        
        // Location that was inside should now generate no alerts
        GeofencingEngine.Location insideLocation = 
            new GeofencingEngine.Location(40.759346, -73.985130, 10.0);
        
        List<GeofencingEngine.GeofenceAlert> alerts = 
            engine.checkLocation("user-123", insideLocation);
        
        assertTrue(alerts.isEmpty());
    }

    @Test
    @DisplayName("Should return false when removing non-existent geofence")
    void testRemoveNonExistentGeofence() {
        assertFalse(engine.removeGeofence("non-existent-id"));
    }

    @Test
    @DisplayName("Should get all geofences")
    void testGetAllGeofences() {
        List<GeofencingEngine.Geofence> geofences = engine.getAllGeofences();
        
        assertNotNull(geofences);
        assertEquals(1, geofences.size());
        assertEquals("test-geofence-1", geofences.get(0).getId());
    }

    @Test
    @DisplayName("Should handle null location gracefully")
    void testNullLocation() {
        assertThrows(NullPointerException.class, () -> {
            engine.checkLocation("user-123", null);
        });
    }

    @Test
    @DisplayName("Should handle null user ID gracefully")
    void testNullUserId() {
        GeofencingEngine.Location location = 
            new GeofencingEngine.Location(40.759346, -73.985130, 10.0);
        
        assertThrows(IllegalArgumentException.class, () -> {
            engine.checkLocation(null, location);
        });
    }
}

// Made with Bob