package com.majorproject.airbnbApp.services;

import com.majorproject.airbnbApp.dtos.approval.ApprovalRequestDto;
import com.majorproject.airbnbApp.dtos.approval.CustomStrategyRequest;
import com.majorproject.airbnbApp.dtos.approval.ManagerRoleRequest;
import com.majorproject.airbnbApp.entities.enums.RequestType;

import java.util.List;

public interface ApprovalService {

    // ── Applicant actions ──────────────────────────────────────────

    /**
     * Current user applies to become a Hotel Manager.
     * Creates a PENDING ApprovalRequest of type MANAGER_ROLE_REQUEST.
     */
    ApprovalRequestDto applyForManagerRole(ManagerRoleRequest request);

    /**
     * Current user (must already be a HOTEL_MANAGER) submits a
     * custom pricing strategy for SuperAdmin approval.
     * Creates a PENDING ApprovalRequest of type CUSTOM_STRATEGY_REQUEST.
     */
    ApprovalRequestDto requestCustomStrategy(CustomStrategyRequest request);

    /**
     * Returns all approval requests submitted by the currently
     * authenticated user, newest first.
     */
    List<ApprovalRequestDto> getMyRequests();

    // ── SuperAdmin actions ─────────────────────────────────────────

    /** All PENDING requests across every type, oldest first. */
    List<ApprovalRequestDto> getAllPendingRequests();

    /**
     * Pending requests filtered by type.
     * e.g. type = MANAGER_ROLE_REQUEST to see only manager applications.
     */
    List<ApprovalRequestDto> getPendingByType(RequestType type);

    /**
     * Approve any request by its ID.
     * Side effects differ by requestType:
     *   MANAGER_ROLE_REQUEST  → upgrades user's role to HOTEL_MANAGER
     *   CUSTOM_STRATEGY       → creates and activates the PricingStrategy entity
     *   HOTEL_ACTIVATION      → sets hotel ACTIVE + initialises inventory
     */
    ApprovalRequestDto approve(Long requestId);

    /**
     * Reject any request by its ID, recording the reason for audit.
     */
    ApprovalRequestDto reject(Long requestId, String reason);
}