package com.majorproject.airbnbApp.controllers;

import com.majorproject.airbnbApp.dtos.Reviews.ReviewDto;
import com.majorproject.airbnbApp.dtos.approval.ApprovalRequestDto;
import com.majorproject.airbnbApp.dtos.approval.RejectApprovalRequest;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.user.UserActivityLogDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;
import com.majorproject.airbnbApp.entities.enums.RequestType;
import com.majorproject.airbnbApp.services.ApprovalService;
import com.majorproject.airbnbApp.services.SuperUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/superUser")
@RequiredArgsConstructor
public class SuperUserController {

    private final SuperUserService superUserService;
    private final ApprovalService  approvalService;   // ← injected here now

    // ── Hotel Onboarding (approval flow) ─────────────────────────────────
    // These three endpoints keep the SAME URLs as before —
    // zero changes needed in Postman or the frontend.

    /**
     * All PENDING requests.
     * Add ?type=HOTEL_ACTIVATION to see only hotel approvals.
     * Add ?type=MANAGER_ROLE_REQUEST to see only manager applications.
     * Add ?type=CUSTOM_STRATEGY_REQUEST to see only strategy requests.
     * Omit ?type to see everything pending across all types.
     */
    @GetMapping("/approvals/pending")
    public ResponseEntity<List<ApprovalRequestDto>> getPendingApprovals(
            @RequestParam(required = false) RequestType type) {
        List<ApprovalRequestDto> result = (type != null)
                ? approvalService.getPendingByType(type)
                : approvalService.getAllPendingRequests();
        return ResponseEntity.ok(result);
    }

    /** Approve any pending request → side effects dispatched by requestType */
    @PatchMapping("/approvals/{requestId}/approve")
    public ResponseEntity<ApprovalRequestDto> approveRequest(
            @PathVariable Long requestId) {
        return ResponseEntity.ok(approvalService.approve(requestId));
    }

    /** Reject any pending request → reason recorded for audit */
    @PatchMapping("/approvals/{requestId}/reject")
    public ResponseEntity<ApprovalRequestDto> rejectRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody RejectApprovalRequest request) {
        return ResponseEntity.ok(approvalService.reject(requestId, request.getReason()));
    }

    // ── Hotel management ──────────────────────────────────────────────────

    /** All hotels — every status */
    @GetMapping("/hotels")
    public ResponseEntity<List<HotelDto>> getAllHotels() {
        return ResponseEntity.ok(superUserService.getAllHotels());
    }

    /** Remove any hotel (inactive / bad behaviour) */
    @DeleteMapping("/hotels/{hotelId}")
    public ResponseEntity<Void> removeHotel(@PathVariable Long hotelId) {
        superUserService.removeHotel(hotelId);
        return ResponseEntity.noContent().build();
    }

    // ── Reviews ───────────────────────────────────────────────────────────

    @GetMapping("/reviews")
    public ResponseEntity<List<ReviewDto>> getAllReviews() {
        return ResponseEntity.ok(superUserService.getAllReviews());
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        superUserService.deleteReview(reviewId);
        return ResponseEntity.noContent().build();
    }

    // ── User Management ───────────────────────────────────────────────────

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(superUserService.getAllUsers());
    }

    @GetMapping("/users/role/{roleName}")
    public ResponseEntity<List<UserDto>> getUsersByRole(@PathVariable String roleName) {
        return ResponseEntity.ok(superUserService.getUsersByRole(roleName));
    }

    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<UserDto> assignRole(
            @PathVariable Long userId,
            @RequestBody RoleUpdateRequest request) {
        return ResponseEntity.ok(superUserService.assignRole(userId, request.role()));
    }

    @PatchMapping("/users/{userId}/suspend")
    public ResponseEntity<UserDto> suspendUser(@PathVariable Long userId) {
        return ResponseEntity.ok(superUserService.suspendUser(userId));
    }

    @PatchMapping("/users/{userId}/activate")
    public ResponseEntity<UserDto> activateUser(@PathVariable Long userId) {
        return ResponseEntity.ok(superUserService.activateUser(userId));
    }

    // ── Activity Logs ─────────────────────────────────────────────────────

    @GetMapping("/users/{userId}/activity")
    public ResponseEntity<List<UserActivityLogDto>> getUserActivityLogs(
            @PathVariable Long userId) {
        return ResponseEntity.ok(superUserService.getUserActivityLogs(userId));
    }

    // ── Inner record ──────────────────────────────────────────────────────
    record RoleUpdateRequest(String role) {}
}