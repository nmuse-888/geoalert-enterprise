package com.ibm.geoalert.jira.dto;

import com.ibm.geoalert.GeofencingEngine;
import com.ibm.geoalert.jira.JiraTicketConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating Jira tickets
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTicketRequest {
    
    @NotNull(message = "Alert is required")
    private GeofencingEngine.GeofenceAlert alert;
    
    private JiraTicketConfig config;
}

// Made with Bob
