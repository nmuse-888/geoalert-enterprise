package com.ibm.geoalert.dto;

import com.ibm.geoalert.GeofencingEngine;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for location updates
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationUpdateResponse {
    
    private String userId;
    private GeofencingEngine.Location location;
    private List<GeofencingEngine.GeofenceAlert> alerts;
    private int alertCount;
    private String message;
}

// Made with Bob
