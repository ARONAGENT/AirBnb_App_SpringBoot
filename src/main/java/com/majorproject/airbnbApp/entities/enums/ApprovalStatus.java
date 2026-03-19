package com.majorproject.airbnbApp.entities.enums;
/**
 * Lifecycle states for every approval request regardless of type.
 */
public enum ApprovalStatus {
    PENDING,
    APPROVED,
    REJECTED,
    EXPIRED      // auto-set by scheduler after 30 days (optional future use)
}
 