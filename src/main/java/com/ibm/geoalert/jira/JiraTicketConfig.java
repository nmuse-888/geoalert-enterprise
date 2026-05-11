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
     * Priority (e.g., "Critical", "High", "Medium", "Low")
     */
    private String priority;
    
    /**
     * Assignee username
     */
    private String assignee;
    
    /**
     * List of labels to add to the ticket
     */
    private List<String> labels;
    
    /**
     * List of component names
     */
    private List<String> components;
    
    /**
     * Custom summary template with placeholders
     * Available placeholders:
     * - {{alertId}}
     * - {{alertType}}
     * - {{userId}}
     * - {{geofenceName}}
     * - {{geofenceId}}
     * - {{timestamp}}
     * - {{latitude}}
     * - {{longitude}}
     * - {{accuracy}}
     */
    private String summaryTemplate;
    
    /**
     * Custom description template with placeholders
     * Uses same placeholders as summaryTemplate
     */
    private String descriptionTemplate;
    
    /**
     * Mapping of alert metadata keys to Jira custom field IDs
     * Example: {"department": "customfield_10001", "severity": "customfield_10002"}
     */
    @Builder.Default
    private Map<String, String> customFieldMapping = Map.of();
    
    /**
     * Additional custom fields to set
     * Example: {"customfield_10003": "Security Team", "customfield_10004": "High"}
     */
    private Map<String, Object> customFields;
    
    /**
     * Whether to auto-assign based on geofence metadata
     */
    @Builder.Default
    private boolean autoAssign = false;
    
    /**
     * Whether to link to parent epic/story (if specified in metadata)
     */
    @Builder.Default
    private boolean linkToParent = false;
    
    /**
     * Parent issue key (if linking to parent)
     */
    private String parentIssueKey;
    
    /**
     * Create a default configuration for security incidents
     */
    public static JiraTicketConfig securityIncident() {
        return JiraTicketConfig.builder()
            .projectKey("SECURITY")
            .issueType("Incident")
            .priority("High")
            .labels(List.of("security", "geoalert", "automated"))
            .summaryTemplate("[Security Alert] {{alertType}} - User {{userId}} at {{geofenceName}}")
            .build();
    }
    
    /**
     * Create a default configuration for operational tasks
     */
    public static JiraTicketConfig operationalTask() {
        return JiraTicketConfig.builder()
            .projectKey("OPS")
            .issueType("Task")
            .priority("Medium")
            .labels(List.of("operations", "geoalert", "automated"))
            .summaryTemplate("[Operations] Geofence {{alertType}} - {{geofenceName}}")
            .build();
    }
    
    /**
     * Create a default configuration for compliance tracking
     */
    public static JiraTicketConfig complianceTracking() {
        return JiraTicketConfig.builder()
            .projectKey("COMPLIANCE")
            .issueType("Task")
            .priority("Medium")
            .labels(List.of("compliance", "audit", "geoalert", "automated"))
            .summaryTemplate("[Compliance] Location Event - {{userId}} {{alertType}} {{geofenceName}}")
            .build();
    }
}

// Made with Bob