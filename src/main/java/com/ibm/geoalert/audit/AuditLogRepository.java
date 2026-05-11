package com.ibm.geoalert.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Repository for Audit Log persistence
 * 
 * @author GeoAlert Team
 * @version 1.0
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {

    /**
     * Find audit logs by user ID within a time range
     */
    List<AuditLog> findByUserIdAndTimestampBetween(
        String userId, Instant startDate, Instant endDate);

    /**
     * Find audit logs by action within a time range
     */
    List<AuditLog> findByActionAndTimestampBetween(
        AuditLog.AuditAction action, Instant startDate, Instant endDate);

    /**
     * Find audit logs by resource type and ID
     */
    List<AuditLog> findByResourceTypeAndResourceId(
        String resourceType, String resourceId);

    /**
     * Find audit logs by tenant ID
     */
    List<AuditLog> findByTenantIdAndTimestampBetween(
        String tenantId, Instant startDate, Instant endDate);

    /**
     * Find failed operations
     */
    List<AuditLog> findBySuccessFalseAndTimestampBetween(
        Instant startDate, Instant endDate);

    /**
     * Find security events
     */
    @Query("SELECT a FROM AuditLog a WHERE a.action IN " +
           "('SECURITY_ALERT', 'SUSPICIOUS_ACTIVITY', 'ACCESS_DENIED') " +
           "AND a.timestamp BETWEEN :startDate AND :endDate")
    List<AuditLog> findSecurityEvents(
        @Param("startDate") Instant startDate, 
        @Param("endDate") Instant endDate);

    /**
     * Find logs by compliance tag
     */
    @Query("SELECT a FROM AuditLog a JOIN a.complianceTags t " +
           "WHERE t = :tag AND a.timestamp BETWEEN :startDate AND :endDate")
    List<AuditLog> findByComplianceTag(
        @Param("tag") String tag,
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate);

    /**
     * Find logs by data classification
     */
    List<AuditLog> findByDataClassificationAndTimestampBetween(
        AuditLog.DataClassification classification, 
        Instant startDate, 
        Instant endDate);

    /**
     * Count logs by user
     */
    long countByUserIdAndTimestampBetween(
        String userId, Instant startDate, Instant endDate);

    /**
     * Count failed operations by user
     */
    long countByUserIdAndSuccessFalseAndTimestampBetween(
        String userId, Instant startDate, Instant endDate);
}

// Made with Bob
