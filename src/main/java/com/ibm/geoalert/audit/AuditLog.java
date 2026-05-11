package com.ibm.geoalert.audit;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Enterprise Audit Log Entity
 * Tracks all system activities for compliance and security
 * 
 * Compliant with:
 * - SOC 2 Type II
 * - GDPR Article 30 (Records of Processing)
 * - HIPAA Security Rule
 * - ISO 27001
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_timestamp", columnList = "timestamp"),
    @Index(name = "idx_audit_user", columnList = "userId"),
    @Index(name = "idx_audit_action", columnList = "action"),
    @Index(name = "idx_audit_resource", columnList = "resourceType,resourceId")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * Timestamp of the action (UTC)
     */
    @Column(nullable = false)
    private Instant timestamp;

    /**
     * User who performed the action
     */
    @Column(nullable = false)
    private String userId;

    /**
     * User's email for correlation
     */
    private String userEmail;

    /**
     * User's IP address
     */
    private String ipAddress;

    /**
     * User agent (browser/app info)
     */
    private String userAgent;

    /**
     * Action performed (CREATE, READ, UPDATE, DELETE, LOGIN, LOGOUT, etc.)
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AuditAction action;

    /**
     * Resource type (GEOFENCE, USER, ALERT, LOCATION, etc.)
     */
    @Column(nullable = false)
    private String resourceType;

    /**
     * Resource ID
     */
    private String resourceId;

    /**
     * Resource name for readability
     */
    private String resourceName;

    /**
     * HTTP method (GET, POST, PUT, DELETE)
     */
    private String httpMethod;

    /**
     * API endpoint called
     */
    private String endpoint;

    /**
     * HTTP status code
     */
    private Integer statusCode;

    /**
     * Success or failure
     */
    @Column(nullable = false)
    private Boolean success;

    /**
     * Error message if failed
     */
    @Column(length = 1000)
    private String errorMessage;

    /**
     * Request duration in milliseconds
     */
    private Long durationMs;

    /**
     * Previous state (for UPDATE/DELETE operations)
     */
    @Column(columnDefinition = "TEXT")
    private String previousState;

    /**
     * New state (for CREATE/UPDATE operations)
     */
    @Column(columnDefinition = "TEXT")
    private String newState;

    /**
     * Additional metadata as JSON
     */
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    /**
     * Tenant ID for multi-tenant deployments
     */
    private String tenantId;

    /**
     * Session ID for correlation
     */
    private String sessionId;

    /**
     * Request ID for distributed tracing
     */
    private String requestId;

    /**
     * Compliance tags (GDPR, HIPAA, SOC2, etc.)
     */
    @ElementCollection
    @CollectionTable(name = "audit_compliance_tags")
    private java.util.List<String> complianceTags;

    /**
     * Data classification (PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED)
     */
    @Enumerated(EnumType.STRING)
    private DataClassification dataClassification;

    /**
     * Retention period in days (for data lifecycle management)
     */
    private Integer retentionDays;

    /**
     * Audit action types
     */
    public enum AuditAction {
        // Authentication
        LOGIN,
        LOGOUT,
        LOGIN_FAILED,
        PASSWORD_CHANGE,
        PASSWORD_RESET,
        MFA_ENABLED,
        MFA_DISABLED,
        
        // CRUD Operations
        CREATE,
        READ,
        UPDATE,
        DELETE,
        BULK_CREATE,
        BULK_UPDATE,
        BULK_DELETE,
        
        // Geofence Operations
        GEOFENCE_CREATED,
        GEOFENCE_UPDATED,
        GEOFENCE_DELETED,
        GEOFENCE_ENTERED,
        GEOFENCE_EXITED,
        
        // Alert Operations
        ALERT_TRIGGERED,
        ALERT_ACKNOWLEDGED,
        ALERT_RESOLVED,
        ALERT_ESCALATED,
        
        // Location Operations
        LOCATION_UPDATED,
        LOCATION_SHARED,
        LOCATION_TRACKING_STARTED,
        LOCATION_TRACKING_STOPPED,
        
        // User Management
        USER_CREATED,
        USER_UPDATED,
        USER_DELETED,
        USER_SUSPENDED,
        USER_ACTIVATED,
        ROLE_ASSIGNED,
        ROLE_REVOKED,
        PERMISSION_GRANTED,
        PERMISSION_REVOKED,
        
        // Data Operations
        DATA_EXPORTED,
        DATA_IMPORTED,
        DATA_DELETED,
        DATA_ANONYMIZED,
        
        // System Operations
        CONFIG_CHANGED,
        INTEGRATION_ENABLED,
        INTEGRATION_DISABLED,
        API_KEY_CREATED,
        API_KEY_REVOKED,
        
        // Compliance
        GDPR_DATA_REQUEST,
        GDPR_DATA_DELETION,
        HIPAA_ACCESS_LOG,
        AUDIT_LOG_ACCESSED,
        
        // Security
        SECURITY_ALERT,
        SUSPICIOUS_ACTIVITY,
        ACCESS_DENIED,
        RATE_LIMIT_EXCEEDED
    }

    /**
     * Data classification levels
     */
    public enum DataClassification {
        PUBLIC,
        INTERNAL,
        CONFIDENTIAL,
        RESTRICTED,
        PHI,  // Protected Health Information (HIPAA)
        PII   // Personally Identifiable Information (GDPR)
    }
}

// Made with Bob
