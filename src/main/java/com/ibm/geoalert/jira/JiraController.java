package com.ibm.geoalert.jira;

import com.ibm.geoalert.GeofencingEngine;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST API Controller for Jira Integration
 * Provides endpoints for creating and managing Jira tickets from alerts
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/jira")
@Tag(name = "Jira Integration", description = "APIs for Jira ticket automation")
public class JiraController {

    @Autowired
    private JiraTicketService jiraTicketService;

    /**
     * Create a Jira ticket from an alert
     * 
     * POST /api/v1/jira/tickets
     */
    @PostMapping("/tickets")
    @Operation(summary = "Create Jira ticket from alert", 
               description = "Automatically create a Jira ticket with pre-filled fields based on alert data")
    public ResponseEntity<JiraTicketResponse> createTicket(@RequestBody CreateTicketRequest request) {
        log.info("Creating Jira ticket for alert: {}", request.getAlert().getId());
        
        try {
            JiraTicketConfig config = request.getConfig() != null 
                ? request.getConfig() 
                : JiraTicketConfig.operationalTask();
            
            String ticketKey = jiraTicketService.createTicketFromAlert(request.getAlert(), config);
            
            if (ticketKey == null) {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(JiraTicketResponse.builder()
                        .success(false)
                        .message("Jira integration not configured or disabled")
                        .build());
            }
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(JiraTicketResponse.builder()
                    .success(true)
                    .ticketKey(ticketKey)
                    .message("Jira ticket created successfully")
                    .alertId(request.getAlert().getId())
                    .build());
                    
        } catch (Exception e) {
            log.error("Failed to create Jira ticket: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(JiraTicketResponse.builder()
                    .success(false)
                    .message("Failed to create Jira ticket: " + e.getMessage())
                    .build());
        }
    }

    /**
     * Update an existing Jira ticket
     * 
     * PUT /api/v1/jira/tickets/{ticketKey}
     */
    @PutMapping("/tickets/{ticketKey}")
    @Operation(summary = "Update Jira ticket", description = "Update fields on an existing Jira ticket")
    public ResponseEntity<Map<String, Object>> updateTicket(
            @PathVariable String ticketKey,
            @RequestBody Map<String, Object> updates) {
        
        log.info("Updating Jira ticket: {}", ticketKey);
        
        try {
            jiraTicketService.updateTicket(ticketKey, updates);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("ticketKey", ticketKey);
            response.put("message", "Ticket updated successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to update Jira ticket {}: {}", ticketKey, e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update ticket: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Add a comment to a Jira ticket
     * 
     * POST /api/v1/jira/tickets/{ticketKey}/comments
     */
    @PostMapping("/tickets/{ticketKey}/comments")
    @Operation(summary = "Add comment to Jira ticket", description = "Add a comment to an existing Jira ticket")
    public ResponseEntity<Map<String, Object>> addComment(
            @PathVariable String ticketKey,
            @RequestBody CommentRequest request) {
        
        log.info("Adding comment to Jira ticket: {}", ticketKey);
        
        try {
            jiraTicketService.addComment(ticketKey, request.getComment());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("ticketKey", ticketKey);
            response.put("message", "Comment added successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to add comment to Jira ticket {}: {}", ticketKey, e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to add comment: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Transition a Jira ticket to a new status
     * 
     * POST /api/v1/jira/tickets/{ticketKey}/transitions
     */
    @PostMapping("/tickets/{ticketKey}/transitions")
    @Operation(summary = "Transition Jira ticket", description = "Move a Jira ticket to a new status")
    public ResponseEntity<Map<String, Object>> transitionTicket(
            @PathVariable String ticketKey,
            @RequestBody TransitionRequest request) {
        
        log.info("Transitioning Jira ticket {} to status {}", ticketKey, request.getTransitionId());
        
        try {
            jiraTicketService.transitionTicket(ticketKey, request.getTransitionId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("ticketKey", ticketKey);
            response.put("transitionId", request.getTransitionId());
            response.put("message", "Ticket transitioned successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to transition Jira ticket {}: {}", ticketKey, e.getMessage(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to transition ticket: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get pre-configured ticket templates
     * 
     * GET /api/v1/jira/templates
     */
    @GetMapping("/templates")
    @Operation(summary = "Get ticket templates", description = "Get pre-configured Jira ticket templates")
    public ResponseEntity<Map<String, JiraTicketConfig>> getTemplates() {
        Map<String, JiraTicketConfig> templates = new HashMap<>();
        templates.put("security", JiraTicketConfig.securityIncident());
        templates.put("operations", JiraTicketConfig.operationalTask());
        templates.put("compliance", JiraTicketConfig.complianceTracking());
        
        return ResponseEntity.ok(templates);
    }

    /**
     * Get my assigned Jira tickets
     *
     * GET /api/v1/jira/my-tickets
     */
    @GetMapping("/my-tickets")
    @Operation(summary = "Get my tickets", description = "Get all Jira tickets assigned to current user with statistics")
    public ResponseEntity<Map<String, Object>> getMyTickets() {
        log.info("Fetching assigned Jira tickets");
        
        try {
            Map<String, Object> ticketData = jiraTicketService.getMyTickets();
            
            if (ticketData.containsKey("error")) {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ticketData);
            }
            
            return ResponseEntity.ok(ticketData);
            
        } catch (Exception e) {
            log.error("Failed to fetch my tickets: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch tickets: " + e.getMessage()));
        }
    }

    // Request/Response DTOs

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CreateTicketRequest {
        private GeofencingEngine.GeofenceAlert alert;
        private JiraTicketConfig config;
    }

    @lombok.Data
    @lombok.Builder
    public static class JiraTicketResponse {
        private boolean success;
        private String ticketKey;
        private String message;
        private String alertId;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CommentRequest {
        private String comment;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class TransitionRequest {
        private String transitionId;
    }
}

// Made with Bob