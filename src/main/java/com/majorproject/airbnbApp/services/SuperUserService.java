package com.majorproject.airbnbApp.services;

import com.majorproject.airbnbApp.dtos.Reviews.ReviewDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.user.UserActivityLogDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;

import java.util.List;

public interface SuperUserService {

    // ── Hotel management (non-approval) ──────────────────────────────────
    // getPendingHotels / approveHotel / rejectHotel are REMOVED.
    // They now live in ApprovalService and are served by
    // SuperAdminApprovalController at the same URL paths.

    void removeHotel(Long hotelId);
    List<HotelDto> getAllHotels();

    // ── Reviews ───────────────────────────────────────────────────────────
    List<ReviewDto> getAllReviews();
    void deleteReview(Long reviewId);

    // ── Role & User Management ────────────────────────────────────────────
    UserDto assignRole(Long userId, String roleName);
    UserDto suspendUser(Long userId);
    UserDto activateUser(Long userId);

    // ── Dashboard / Users ─────────────────────────────────────────────────
    List<UserDto> getAllUsers();
    List<UserDto> getUsersByRole(String roleName);

    // ── Activity Logs ─────────────────────────────────────────────────────
    List<UserActivityLogDto> getUserActivityLogs(Long userId);
}