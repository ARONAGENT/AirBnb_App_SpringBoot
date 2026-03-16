package com.majorproject.airbnbApp.services;

import com.majorproject.airbnbApp.dtos.Reviews.ReviewDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelApprovalRequestDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.user.UserActivityLogDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;
import com.majorproject.airbnbApp.entities.HotelApprovalRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface SuperUserService {

    // ── Hotel Onboarding ──────────────────────────────────────────────────
    List<HotelApprovalRequestDto> getPendingHotels();
    HotelApprovalRequestDto approveHotel(Long hotelId);
    HotelApprovalRequestDto rejectHotel(Long hotelId,String reason);        // reject + delete pending hotel


    void removeHotel(Long hotelId);        // remove any active hotel
    List<HotelDto> getAllHotels();         // all hotels, all statuses

    // ── Reviews ──────────────────────────────────────────────────────────
    List<ReviewDto> getAllReviews();
    void deleteReview(Long reviewId);

    // ── Role & User Management ────────────────────────────────────────────
    UserDto assignRole(Long userId, String roleName);
    UserDto suspendUser(Long userId);
    UserDto activateUser(Long userId);

    // ── Dashboard / Users ────────────────────────────────────────────────
    List<UserDto> getAllUsers();
    List<UserDto> getUsersByRole(String roleName);

    // ── Activity Logs ─────────────────────────────────────────────────────
    List<UserActivityLogDto> getUserActivityLogs(Long userId);
}