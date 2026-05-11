package com.ibm.geoalert.jira;

import com.ibm.geoalert.GeofencingEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Jira Ticket Automation Service
 * Automatically creates and pre-fills Jira tickets based on geofence alerts
 * 
 * Features:
 * - Auto-create tickets for critical alerts
 * - Pre-fill fields based on alert context
 * - Support for custom field mapping
 * - Configurable ticket templates
 * - Query assigned tickets
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Slf4j
@Service
public class JiraTicketService {

    @Value("${jira.url:}")
    private String jiraUrl;

    @Value("${jira.username:}")
    private String jiraUsername;

    @Value("${jira.api-token:}")
    private String jiraApiToken;

    @Value("${jira.project-key:GEOALERT}")
    private String defaultProjectKey;

    @Value("${jira.auto-create-enabled:false}")
    private boolean autoCreateEnabled;

    private final RestTemplate restTemplate;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

    public JiraTicketService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Get tickets assigned to current user
     */
    public Map<String, Object> getMyTickets() {
        if (jiraUrl == null || jiraUrl.isEmpty()) {
            log.warn("Jira URL not configured");
            return Map.of("error", "Jira not configured");
        }

        try {
            String jql = "assignee = currentUser() AND resolution = Unresolved ORDER BY updated DESC";
            String url = jiraUrl + "/rest/api/2/search?jql=" + 
                        java.net.URLEncoder.encode(jql, "UTF-8") + 
                        "&maxResults=100&fields=summary,status,priority,created,updated,issuetype";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(jiraUsername, jiraApiToken);
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return processTicketData(response.getBody());
            }
            
            return Map.of("error", "Failed to fetch tickets");
            
        } catch (Exception e) {
            log.error("Failed to fetch Jira tickets: {}", e.getMessage(), e);
            return Map.of("error", e.getMessage());
        }
    }

    /**
     * Process ticket data for dashboard
     */
    private Map<String, Object> processTicketData(Map<String, Object> jiraResponse) {
        List<Map<String, Object>> issues = (List<Map<String, Object>>) jiraResponse.get("issues");
        
        if (issues == null || issues.isEmpty()) {
            return Map.of(
                "total", 0,
                "byStatus", Map.of(),
                "byPriority", Map.of(),
                "byType", Map.of(),
                "tickets", List.of()
            );
        }

        Map<String, Integer> byStatus = new HashMap<>();
        Map<String, Integer> byPriority = new HashMap<>();
        Map<String, Integer> byType = new HashMap<>();
        List<Map<String, Object>> ticketList = new ArrayList<>();

        for (Map<String, Object> issue : issues) {
            Map<String, Object> fields = (Map<String, Object>) issue.get("fields");
            
            // Count by status
            Map<String, Object> status = (Map<String, Object>) fields.get("status");
            String statusName = (String) status.get("name");
            byStatus.put(statusName, byStatus.getOrDefault(statusName, 0) + 1);
            
            // Count by priority
            Map<String, Object> priority = (Map<String, Object>) fields.get("priority");
            if (priority != null) {
                String priorityName = (String) priority.get("name");
                byPriority.put(priorityName, byPriority.getOrDefault(priorityName, 0) + 1);
            }
            
            // Count by type
            Map<String, Object> issueType = (Map<String, Object>) fields.get("issuetype");
            String typeName = (String) issueType.get("name");
            byType.put(typeName, byType.getOrDefault(typeName, 0) + 1);
            
            // Add to ticket list
            ticketList.add(Map.of(
                "key", issue.get("key"),
                "summary", fields.get("summary"),
                "status", statusName,
                "priority", priority != null ? priority.get("name") : "None",
                "type", typeName,
                "created", fields.get("created"),
                "updated", fields.get("updated")
            ));
        }

        return Map.of(
            "total", issues.size(),
            "byStatus", byStatus,
            "byPriority", byPriority,
            "byType", byType,
            "tickets", ticketList
        );
    }

    /**
     * Create a Jira ticket from a geofence alert
     * 
     * @param alert The geofence alert
     * @param config Ticket configuration
     * @return The created ticket key (e.g., "GEOALERT-123")
     */
    public String createTicketFromAlert(GeofencingEngine.GeofenceAlert alert, JiraTicketConfig config) {
        if (!autoCreateEnabled) {
            log.warn("Jira auto-create is disabled. Enable with jira.auto-create-enabled=true");
            return null;
        }

        if (jiraUrl == null || jiraUrl.isEmpty()) {
            log.error("Jira URL not configured. Set jira.url in application.yml");
            return null;
        }

        try {
            Map<String, Object> issueData = buildIssueData(alert, config);
            String ticketKey = createJiraIssue(issueData);
            
            log.info("Created Jira ticket {} for alert {}", ticketKey, alert.getId());
            return ticketKey;
            
        } catch (Exception e) {
            log.error("Failed to create Jira ticket for alert {}: {}", alert.getId(), e.getMessage(), e);
            return null;
        }
    }

    /**
     * Build Jira issue data with pre-filled fields
     */
    private Map<String, Object> buildIssueData(GeofencingEngine.GeofenceAlert alert, JiraTicketConfig config) {
        Map<String, Object> fields = new HashMap<>();
        
        // Project
        Map<String, String> project = new HashMap<>();
        project.put("key", config.getProjectKey() != null ? config.getProjectKey() : defaultProjectKey);
        fields.put("project", project);
        
        // Issue Type
        Map<String, String> issueType = new HashMap<>();
        issueType.put("name", config.getIssueType() != null ? config.getIssueType() : "Task");
        fields.put("issuetype", issueType);
        
        // Summary - Pre-filled with alert details
        String summary = buildSummary(alert, config);
        fields.put("summary", summary);
        
        // Description - Pre-filled with comprehensive alert information
        String description = buildDescription(alert, config);
        fields.put("description", description);
        
        // Priority
        if (config.getPriority() != null) {
            Map<String, String> priority = new HashMap<>();
            priority.put("name", config.getPriority());
            fields.put("priority", priority);
        } else {
            // Auto-determine priority based on alert type
            Map<String, String> priority = new HashMap<>();
            priority.put("name", determinePriority(alert));
            fields.put("priority", priority);
        }
        
        // Labels - Pre-filled with context
        List<String> labels = new ArrayList<>();
        labels.add("geoalert");
        labels.add("automated");
        labels.add(alert.getType().toString().toLowerCase());
        if (config.getLabels() != null) {
            labels.addAll(config.getLabels());
        }
        fields.put("labels", labels);
        
        // Assignee (if specified)
        if (config.getAssignee() != null) {
            Map<String, String> assignee = new HashMap<>();
            assignee.put("name", config.getAssignee());
            fields.put("assignee", assignee);
        }
        
        // Components (if specified)
        if (config.getComponents() != null && !config.getComponents().isEmpty()) {
            List<Map<String, String>> components = new ArrayList<>();
            for (String component : config.getComponents()) {
                Map<String, String> comp = new HashMap<>();
                comp.put("name", component);
                components.add(comp);
            }
            fields.put("components", components);
        }
        
        // Custom fields from metadata
        if (alert.getMetadata() != null) {
            for (Map.Entry<String, Object> entry : alert.getMetadata().entrySet()) {
                String customFieldId = config.getCustomFieldMapping().get(entry.getKey());
                if (customFieldId != null) {
                    fields.put(customFieldId, entry.getValue());
                }
            }
        }
        
        // Additional custom fields from config
        if (config.getCustomFields() != null) {
            fields.putAll(config.getCustomFields());
        }
        
        Map<String, Object> issue = new HashMap<>();
        issue.put("fields", fields);
        
        return issue;
    }

    /**
     * Build ticket summary with alert context
     */
    private String buildSummary(GeofencingEngine.GeofenceAlert alert, JiraTicketConfig config) {
        if (config.getSummaryTemplate() != null) {
            return replacePlaceholders(config.getSummaryTemplate(), alert);
        }
        
        // Default summary format
        return String.format("[GeoAlert] %s - User %s %s geofence '%s'",
            alert.getType(),
            alert.getUserId(),
            alert.getType() == GeofencingEngine.AlertType.ENTER ? "entered" : "exited",
            alert.getGeofenceName()
        );
    }

    /**
     * Build detailed ticket description
     */
    private String buildDescription(GeofencingEngine.GeofenceAlert alert, JiraTicketConfig config) {
        if (config.getDescriptionTemplate() != null) {
            return replacePlaceholders(config.getDescriptionTemplate(), alert);
        }
        
        // Default description format
        StringBuilder desc = new StringBuilder();
        desc.append("h2. Geofence Alert Details\n\n");
        desc.append("*Alert ID:* ").append(alert.getId()).append("\n");
        desc.append("*Alert Type:* ").append(alert.getType()).append("\n");
        desc.append("*User ID:* ").append(alert.getUserId()).append("\n");
        desc.append("*Geofence:* ").append(alert.getGeofenceName()).append(" (").append(alert.getGeofenceId()).append(")\n");
        desc.append("*Timestamp:* ").append(formatTimestamp(alert.getTimestamp())).append("\n\n");
        
        desc.append("h3. Location Information\n\n");
        if (alert.getLocation() != null) {
            desc.append("*Latitude:* ").append(alert.getLocation().getLatitude()).append("\n");
            desc.append("*Longitude:* ").append(alert.getLocation().getLongitude()).append("\n");
            desc.append("*Accuracy:* ").append(alert.getLocation().getAccuracy()).append(" meters\n");
            desc.append("*Location Timestamp:* ").append(formatTimestamp(alert.getLocation().getTimestamp())).append("\n\n");
        }
        
        if (alert.getMetadata() != null && !alert.getMetadata().isEmpty()) {
            desc.append("h3. Additional Context\n\n");
            for (Map.Entry<String, Object> entry : alert.getMetadata().entrySet()) {
                desc.append("*").append(entry.getKey()).append(":* ").append(entry.getValue()).append("\n");
            }
            desc.append("\n");
        }
        
        desc.append("h3. Actions Required\n\n");
        desc.append("# Review the alert details\n");
        desc.append("# Verify the user's location and activity\n");
        desc.append("# Take appropriate action based on your organization's policies\n");
        desc.append("# Update this ticket with resolution details\n\n");
        
        desc.append("---\n");
        desc.append("_This ticket was automatically created by GeoAlert Enterprise_\n");
        
        return desc.toString();
    }

    /**
     * Determine priority based on alert characteristics
     */
    private String determinePriority(GeofencingEngine.GeofenceAlert alert) {
        // Check metadata for priority hints
        if (alert.getMetadata() != null) {
            Object priorityHint = alert.getMetadata().get("priority");
            if (priorityHint != null) {
                return priorityHint.toString();
            }
            
            // Check for critical indicators
            Object isCritical = alert.getMetadata().get("critical");
            if (Boolean.TRUE.equals(isCritical)) {
                return "Critical";
            }
            
            Object isUrgent = alert.getMetadata().get("urgent");
            if (Boolean.TRUE.equals(isUrgent)) {
                return "High";
            }
        }
        
        // Default priority based on alert type
        return alert.getType() == GeofencingEngine.AlertType.EXIT ? "Medium" : "Low";
    }

    /**
     * Replace placeholders in templates
     */
    private String replacePlaceholders(String template, GeofencingEngine.GeofenceAlert alert) {
        String result = template;
        result = result.replace("{{alertId}}", alert.getId());
        result = result.replace("{{alertType}}", alert.getType().toString());
        result = result.replace("{{userId}}", alert.getUserId());
        result = result.replace("{{geofenceName}}", alert.getGeofenceName());
        result = result.replace("{{geofenceId}}", alert.getGeofenceId());
        result = result.replace("{{timestamp}}", formatTimestamp(alert.getTimestamp()));
        
        if (alert.getLocation() != null) {
            result = result.replace("{{latitude}}", String.valueOf(alert.getLocation().getLatitude()));
            result = result.replace("{{longitude}}", String.valueOf(alert.getLocation().getLongitude()));
            result = result.replace("{{accuracy}}", String.valueOf(alert.getLocation().getAccuracy()));
        }
        
        return result;
    }

    /**
     * Format timestamp for display
     */
    private String formatTimestamp(Instant timestamp) {
        if (timestamp == null) return "N/A";
        return dateFormatter.format(timestamp.atZone(ZoneId.systemDefault()));
    }

    /**
     * Create Jira issue via REST API
     */
    private String createJiraIssue(Map<String, Object> issueData) {
        String url = jiraUrl + "/rest/api/2/issue";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth(jiraUsername, jiraApiToken);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(issueData, headers);
        
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        
        if (response.getStatusCode() == HttpStatus.CREATED && response.getBody() != null) {
            return (String) response.getBody().get("key");
        }
        
        throw new RuntimeException("Failed to create Jira issue: " + response.getStatusCode());
    }

    /**
     * Update an existing Jira ticket
     */
    public void updateTicket(String ticketKey, Map<String, Object> updates) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey;
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth(jiraUsername, jiraApiToken);
        
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("fields", updates);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(updateData, headers);
        
        restTemplate.put(url, request);
        log.info("Updated Jira ticket {}", ticketKey);
    }

    /**
     * Add a comment to a Jira ticket
     */
    public void addComment(String ticketKey, String comment) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey + "/comment";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth(jiraUsername, jiraApiToken);
        
        Map<String, Object> commentData = new HashMap<>();
        commentData.put("body", comment);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(commentData, headers);
        
        restTemplate.postForEntity(url, request, Map.class);
        log.info("Added comment to Jira ticket {}", ticketKey);
    }

    /**
     * Transition a Jira ticket to a new status
     */
    public void transitionTicket(String ticketKey, String transitionId) {
        String url = jiraUrl + "/rest/api/2/issue/" + ticketKey + "/transitions";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth(jiraUsername, jiraApiToken);
        
        Map<String, Object> transitionData = new HashMap<>();
        Map<String, String> transition = new HashMap<>();
        transition.put("id", transitionId);
        transitionData.put("transition", transition);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(transitionData, headers);
        
        restTemplate.postForEntity(url, request, Map.class);
        log.info("Transitioned Jira ticket {} to status {}", ticketKey, transitionId);
    }
}

// Made with Bob