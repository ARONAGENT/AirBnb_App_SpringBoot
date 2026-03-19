package com.majorproject.airbnbApp.entities;

import com.majorproject.airbnbApp.entities.enums.ApprovalStatus;
import com.majorproject.airbnbApp.entities.enums.RequestType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * Single generic approval table for ALL request types.
 *
 * ┌──────────────────────────────────────────────────────────────┐
 * │  requestType          │  payloadJson shape                   │
 * ├──────────────────────────────────────────────────────────────┤
 * │  HOTEL_ACTIVATION     │  { "hotelId": 5 }                    │
 * │  MANAGER_ROLE_REQUEST │  { "documentType": "AADHAAR",        │
 * │                       │    "documentLastFour": "1234",       │
 * │                       │    "experience": 3,                  │
 * │                       │    "propertyCount": 2,               │
 * │                       │    "reason": "...",                  │
 * │                       │    "acceptedTerms": true,            │
 * │                       │    "acceptedFraudPolicy": true }     │
 * │  CUSTOM_STRATEGY      │  { "strategyName": "Weekend Surge",  │
 * │                       │    "description": "...",             │
 * │                       │    "useCaseType": "SURGE",           │
 * │                       │    "factor": 1.5,                    │
 * │                       │    "minPrice": 1000,                 │
 * │                       │    "maxPrice": 10000,                │
 * │                       │    "scope": "HOTEL",                 │
 * │                       │    "scopeRefId": 6,                  │
 * │                       │    "triggerCondition": "WEEKEND",    │
 * │                       │    "justification": "..." }          │
 * └──────────────────────────────────────────────────────────────┘
 */
@Entity
@Table(name = "approval_requests")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── What kind of request is this? ─────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestType requestType;

    // ── Who submitted it? ─────────────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id", nullable = false)
    private User requestedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    // ── Current state ─────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApprovalStatus status = ApprovalStatus.PENDING;

    // ── Type-specific data stored as JSON column ──────────────────
    // Requires Hibernate 6+ and a JSON-capable DB column (TEXT works too)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "TEXT", nullable = false)
    private String payloadJson;

    // ── Review metadata (audit) ───────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private User reviewedBy;

    private LocalDateTime reviewedAt;

    @Column(length = 1000)
    private String rejectionReason;
}