package com.majorproject.airbnbApp.controllers;

import com.majorproject.airbnbApp.dtos.Reviews.ReviewDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelApprovalRequestDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.hotel.RejectRequest;
import com.majorproject.airbnbApp.dtos.user.UserActivityLogDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;
import com.majorproject.airbnbApp.services.SuperUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/superUser")
@RequiredArgsConstructor
public class SuperUserController {

    private final SuperUserService superUserService;

    // ── Hotel Onboarding ──────────────────────────────────────────────────

    /** All hotels — every status */
    @GetMapping("/hotels")
    public ResponseEntity<List<HotelDto>> getAllHotels() {
        return ResponseEntity.ok(superUserService.getAllHotels());
    }

    @GetMapping("/approvals/pending")
    public ResponseEntity<List<HotelApprovalRequestDto>> getPendingApprovals() {
        return ResponseEntity.ok(superUserService.getPendingHotels());
    }

    /** Approve a pending hotel request → ACTIVE + inventory initialised */
    @PatchMapping("/approvals/{requestId}/approve")
    public ResponseEntity<HotelApprovalRequestDto> approveHotel(@PathVariable Long requestId) {
        return ResponseEntity.ok(superUserService.approveHotel(requestId));
    }

    /** Reject a pending hotel request → REJECTED + reason recorded */
    @PatchMapping("/approvals/{requestId}/reject")
    public ResponseEntity<HotelApprovalRequestDto> rejectHotel(
            @PathVariable Long requestId,
            @RequestBody RejectRequest request) {
        return ResponseEntity.ok(superUserService.rejectHotel(requestId, request.getReason()));
    }
    /** Remove any hotel (inactive/bad behaviour) */
    @DeleteMapping("/hotels/{hotelId}")
    public ResponseEntity<Void> removeHotel(@PathVariable Long hotelId) {
        superUserService.removeHotel(hotelId);
        return ResponseEntity.noContent().build();
    }

    // ── Reviews ───────────────────────────────────────────────────────────

    /** All reviews platform-wide */
    @GetMapping("/reviews")
    public ResponseEntity<List<ReviewDto>> getAllReviews() {
        return ResponseEntity.ok(superUserService.getAllReviews());
    }

    /** Delete any review */
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        superUserService.deleteReview(reviewId);
        return ResponseEntity.noContent().build();
    }

    // ── User Management ───────────────────────────────────────────────────

    /** All users */
    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(superUserService.getAllUsers());
    }

    /** Users filtered by role: GUEST | HOTEL_MANAGER | SUPER_USER */
    @GetMapping("/users/role/{roleName}")
    public ResponseEntity<List<UserDto>> getUsersByRole(@PathVariable String roleName) {
        return ResponseEntity.ok(superUserService.getUsersByRole(roleName));
    }

    /** Assign a role to a user */
    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<UserDto> assignRole(
            @PathVariable Long userId,
            @RequestBody RoleUpdateRequest request) {
        return ResponseEntity.ok(superUserService.assignRole(userId, request.role()));
    }

    /** Suspend a user — JWT rejected on next request */
    @PatchMapping("/users/{userId}/suspend")
    public ResponseEntity<UserDto> suspendUser(@PathVariable Long userId) {
        return ResponseEntity.ok(superUserService.suspendUser(userId));
    }

    /** Reactivate a suspended user */
    @PatchMapping("/users/{userId}/activate")
    public ResponseEntity<UserDto> activateUser(@PathVariable Long userId) {
        return ResponseEntity.ok(superUserService.activateUser(userId));
    }

    // ── Activity Logs ─────────────────────────────────────────────────────

    /** Login/logout + booking/review activity for a specific user */
    @GetMapping("/users/{userId}/activity")
    public ResponseEntity<List<UserActivityLogDto>> getUserActivityLogs(@PathVariable Long userId) {
        return ResponseEntity.ok(superUserService.getUserActivityLogs(userId));
    }

    // ── Inner record for role update request body ─────────────────────────
    record RoleUpdateRequest(String role) {}
}