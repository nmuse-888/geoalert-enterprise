package com.ibm.geoalert.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Enterprise Audit Service
 * Provides comprehensive audit logging for compliance and security
 * 
 * Features:
 * - Asynchronous logging (non-blocking)
 * - Automatic metadata capture
 * - Compliance tagging
 * - Data classification
 * - Retention management
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Slf4j
@Service
public class AuditService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Log an audit event asynchronously
     */
    @Async
    @Transactional
    public void logAudit(AuditLog auditLog) {
        try {
            // Set timestamp if not provided
            if (auditLog.getTimestamp() == null) {
                auditLog.setTimestamp(Instant.now());
            }

            // Set default retention if not specified
            if (auditLog.getRetentionDays() == null) {
                auditLog.setRetentionDays(determineRetentionPeriod(auditLog));
            }

            // Save to database
            auditLogRepository.save(auditLog);
            
            log.debug("Audit log created: {} - {} by {}", 
                auditLog.getAction(), auditLog.getResourceType(), auditLog.getUserId());
                
        } catch (Exception e) {
            // Never fail the main operation due to audit logging
            log.error("Failed to save audit log: {}", e.getMessage(), e);
        }
    }

    /**
     * Log a successful operation
     */
    public void logSuccess(String userId, AuditLog.AuditAction action, 
                          String resourceType, String resourceId, 
                          Map<String, Object> metadata) {
        AuditLog auditLog = AuditLog.builder()
            .userId(userId)
            .action(action)
            .resourceType(resourceType)
            .resourceId(resourceId)
            .success(true)
            .metadata(metadata)
            .build();
            
        logAudit(auditLog);
    }

    /**
     * Log a failed operation
     */
    public void logFailure(String userId, AuditLog.AuditAction action,
                          String resourceType, String resourceId,
                          String errorMessage, Map<String, Object> metadata) {
        AuditLog auditLog = AuditLog.builder()
            .userId(userId)
            .action(action)
            .resourceType(resourceType)
            .resourceId(resourceId)
            .success(false)
            .errorMessage(errorMessage)
            .metadata(metadata)
            .build();
            
        logAudit(auditLog);
    }

    /**
     * Log authentication event
     */
    public void logAuthentication(String userId, String userEmail, String ipAddress,
                                  AuditLog.AuditAction action, boolean success,
                                  String errorMessage) {
        AuditLog auditLog = AuditLog.builder()
            .userId(userId)
            .userEmail(userEmail)
            .ipAddress(ipAddress)
            .action(action)
            .resourceType("AUTHENTICATION")
            .success(success)
            .errorMessage(errorMessage)
            .dataClassification(AuditLog.DataClassification.CONFIDENTIAL)
            .complianceTags(List.of("SOC2", "ISO27001"))
            .build();
            
        logAudit(auditLog);
    }

    /**
     * Log data access (GDPR/HIPAA compliance)
     */
    public void logDataAccess(String userId, String resourceType, String resourceId,
                             AuditLog.AuditAction action, boolean containsPII,
                             boolean containsPHI) {
        AuditLog.DataClassification classification = AuditLog.DataClassification.INTERNAL;
        List<String> tags = List.of("DATA_ACCESS");
        
        if (containsPHI) {
            classification = AuditLog.DataClassification.PHI;
            tags = List.of("HIPAA", "PHI");
        } else if (containsPII) {
            classification = AuditLog.DataClassification.PII;
            tags = List.of("GDPR", "PII");
        }
        
        AuditLog auditLog = AuditLog.builder()
            .userId(userId)
            .action(action)
            .resourceType(resourceType)
            .resourceId(resourceId)
            .success(true)
            .dataClassification(classification)
            .complianceTags(tags)
            .build();
            
        logAudit(auditLog);
    }

    /**
     * Log API request
     */
    public void logApiRequest(String userId, String httpMethod, String endpoint,
                             Integer statusCode, Long durationMs, String ipAddress,
                             String userAgent) {
        AuditLog auditLog = AuditLog.builder()
            .userId(userId)
            .action(AuditLog.AuditAction.READ)
            .resourceType("API")
            .httpMethod(httpMethod)
            .endpoint(endpoint)
            .statusCode(statusCode)
            .durationMs(durationMs)
            .ipAddress(ipAddress)
            .userAgent(userAgent)
            .success(statusCode < 400)
            .build();
            
        logAudit(auditLog);
    }

    /**
     * Log state change with before/after
     */
    public void logStateChange(String userId, AuditLog.AuditAction action,
                              String resourceType, String resourceId,
                              Object previousState, Object newState) {
        try {
            String previousJson = previousState != null 
                ? objectMapper.writeValueAsString(previousState) : null;
            String newJson = newState != null 
                ? objectMapper.writeValueAsString(newState) : null;
                
            AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .previousState(previousJson)
                .newState(newJson)
                .success(true)
                .build();
                
            logAudit(auditLog);
            
        } catch (Exception e) {
            log.error("Failed to serialize state for audit log: {}", e.getMessage());
        }
    }

    /**
     * Log security event
     */
    public void logSecurityEvent(String userId, AuditLog.AuditAction action,
                                String description, String ipAddress,
                                Map<String, Object> metadata) {
        AuditLog auditLog = AuditLog.builder()
            .userId(userId)
            .action(action)
            .resourceType("SECURITY")
            .ipAddress(ipAddress)
            .errorMessage(description)
            .success(false)
            .metadata(metadata)
            .dataClassification(AuditLog.DataClassification.RESTRICTED)
            .complianceTags(List.of("SECURITY", "SOC2"))
            .build();
            
        logAudit(auditLog);
    }

    /**
     * Log GDPR data request
     */
    public void logGdprRequest(String userId, String requestType, String dataSubject) {
        AuditLog auditLog = AuditLog.builder()
            .userId(userId)
            .action(AuditLog.AuditAction.GDPR_DATA_REQUEST)
            .resourceType("GDPR_REQUEST")
            .resourceId(dataSubject)
            .success(true)
            .dataClassification(AuditLog.DataClassification.PII)
            .complianceTags(List.of("GDPR", "DATA_PRIVACY"))
            .retentionDays(2555) // 7 years for GDPR compliance
            .metadata(Map.of("requestType", requestType))
            .build();
            
        logAudit(auditLog);
    }

    /**
     * Determine retention period based on data classification and compliance
     */
    private Integer determineRetentionPeriod(AuditLog auditLog) {
        // GDPR/HIPAA compliance requires longer retention
        if (auditLog.getComplianceTags() != null) {
            if (auditLog.getComplianceTags().contains("HIPAA")) {
                return 2555; // 7 years for HIPAA
            }
            if (auditLog.getComplianceTags().contains("GDPR")) {
                return 2555; // 7 years for GDPR
            }
            if (auditLog.getComplianceTags().contains("SOC2")) {
                return 365; // 1 year for SOC2
            }
        }
        
        // Security events - longer retention
        if (auditLog.getAction() == AuditLog.AuditAction.SECURITY_ALERT ||
            auditLog.getAction() == AuditLog.AuditAction.SUSPICIOUS_ACTIVITY) {
            return 730; // 2 years
        }
        
        // Authentication events
        if (auditLog.getResourceType() != null && 
            auditLog.getResourceType().equals("AUTHENTICATION")) {
            return 365; // 1 year
        }
        
        // Default retention
        return 90; // 90 days
    }

    /**
     * Query audit logs (for compliance reporting)
     */
    public List<AuditLog> findByUserId(String userId, Instant startDate, Instant endDate) {
        return auditLogRepository.findByUserIdAndTimestampBetween(userId, startDate, endDate);
    }

    /**
     * Query audit logs by action
     */
    public List<AuditLog> findByAction(AuditLog.AuditAction action, Instant startDate, Instant endDate) {
        return auditLogRepository.findByActionAndTimestampBetween(action, startDate, endDate);
    }

    /**
     * Query audit logs by resource
     */
    public List<AuditLog> findByResource(String resourceType, String resourceId) {
        return auditLogRepository.findByResourceTypeAndResourceId(resourceType, resourceId);
    }
}

// Made with Bob
