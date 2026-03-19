package com.majorproject.airbnbApp.repositories;

import com.majorproject.airbnbApp.entities.ApprovalRequest;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.ApprovalStatus;
import com.majorproject.airbnbApp.entities.enums.RequestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {

    // ── SuperAdmin panel queries ───────────────────────────────────

    /** All pending requests — oldest first so nothing gets missed */
    List<ApprovalRequest> findByStatusOrderBySubmittedAtAsc(ApprovalStatus status);

    /** Filter by type — e.g. only MANAGER_ROLE_REQUEST or only CUSTOM_STRATEGY */
    List<ApprovalRequest> findByRequestTypeAndStatusOrderBySubmittedAtAsc(
            RequestType requestType, ApprovalStatus status);

    /** Full history for a specific type (all statuses) */
    List<ApprovalRequest> findByRequestTypeOrderBySubmittedAtDesc(RequestType requestType);

    // ── Duplicate-prevention checks ───────────────────────────────

    /**
     * Prevents a user from submitting the same type of request twice
     * while one is already pending.
     */
    boolean existsByRequestedByAndRequestTypeAndStatus(
            User requestedBy, RequestType requestType, ApprovalStatus status);

    // ── Applicant's own history ────────────────────────────────────

    /** All requests submitted by a specific user, newest first */
    List<ApprovalRequest> findByRequestedByOrderBySubmittedAtDesc(User requestedBy);

    /** A user's requests filtered by type */
    List<ApprovalRequest> findByRequestedByAndRequestTypeOrderBySubmittedAtDesc(
            User requestedBy, RequestType requestType);
}