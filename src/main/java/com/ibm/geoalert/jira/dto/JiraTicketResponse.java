package com.ibm.geoalert.jira.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for Jira ticket operations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JiraTicketResponse {
    
    private boolean success;
    private String ticketKey;
    private String ticketUrl;
    private String alertId;
    private String message;
    private String error;
}

// Made with Bob
