package com.ibm.geoalert.exception;

/**
 * Exception thrown when a geofence is not found
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
public class GeofenceNotFoundException extends RuntimeException {
    
    public GeofenceNotFoundException(String message) {
        super(message);
    }
    
    public GeofenceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static GeofenceNotFoundException forId(String id) {
        return new GeofenceNotFoundException("Geofence not found with ID: " + id);
    }
}

// Made with Bob