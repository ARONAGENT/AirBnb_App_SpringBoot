package com.majorproject.airbnbApp.dtos.approval;

import com.majorproject.airbnbApp.entities.enums.ApprovalStatus;
import com.majorproject.airbnbApp.entities.enums.RequestType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Unified response DTO for every approval request type.
 *
 * The `payload` field is a raw Object so the frontend receives
 * the fully deserialized JSON regardless of request type.
 * SuperAdmin and the applicant both use this same DTO.
 */
@Data
public class ApprovalRequestDto {

    private Long id;
    private RequestType requestType;
    private ApprovalStatus status;

    // ── Submitter info ─────────────────────────────────────────────
    private Long requestedById;
    private String requestedByName;
    private String requestedByEmail;
    private LocalDateTime submittedAt;

    // ── Type-specific payload (deserialized from JSON) ─────────────
    /**
     * For HOTEL_ACTIVATION     → HotelActivationPayload
     * For MANAGER_ROLE_REQUEST → ManagerRolePayload
     * For CUSTOM_STRATEGY      → CustomStrategyPayload
     */
    private Object payload;

    // ── Review audit ───────────────────────────────────────────────
    private String reviewedByEmail;
    private LocalDateTime reviewedAt;
    private String rejectionReason;
}