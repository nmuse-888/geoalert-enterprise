
package com.ibm.geoalert.jira;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Configuration for Jira ticket creation
 * Allows customization of ticket fields and templates
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JiraTicketConfig {
    
    /**
     * Jira project key (e.g., "GEOALERT", "SECURITY", "OPS")
     */
    private String projectKey;
    
    /**
     * Issue type (e.g., "Task", "Bug", "Incident", "Story")
     */
    private String issueType;
    
    /**
