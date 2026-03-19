package com.majorproject.airbnbApp.services.impl;

import com.majorproject.airbnbApp.dtos.Reviews.ReviewDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.user.UserActivityLogDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;
import com.majorproject.airbnbApp.entities.Hotel;
import com.majorproject.airbnbApp.entities.Room;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.Role;
import com.majorproject.airbnbApp.exceptions.ResourceNotFoundException;
import com.majorproject.airbnbApp.repositories.*;
import com.majorproject.airbnbApp.services.InventoryService;
import com.majorproject.airbnbApp.services.SuperUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuperUserServiceImpl implements SuperUserService {

    private final HotelRepository        hotelRepository;
    private final UserRepository         userRepository;
    private final RoomRepository         roomRepository;
    private final ReviewRepository       reviewRepository;
    private final UserActivityRepository activityLogRepository;
    private final InventoryService       inventoryService;
    private final ModelMapper            modelMapper;

    // NOTE: approvalRequestRepository is intentionally NOT here.
    // All approval logic (getPendingHotels, approveHotel, rejectHotel)
    // now lives in ApprovalServiceImpl. SuperUserController calls
    // ApprovalService directly for those endpoints.

    // ── Hotel management (non-approval) ──────────────────────────────────

    @Override
    @Transactional
    public void removeHotel(Long hotelId) {
        log.info("SuperUser removing hotel ID: {}", hotelId);
        Hotel hotel = findHotelById(hotelId);
        for (Room room : hotel.getRooms()) {
            inventoryService.deleteAllInventories(room);
            roomRepository.deleteById(room.getId());
        }
        hotelRepository.delete(hotel);
        log.info("Hotel [{}] removed", hotelId);
    }

    @Override
    public List<HotelDto> getAllHotels() {
        log.info("SuperUser fetching ALL hotels");
        return hotelRepository.findAll()
                .stream()
                .map(h -> modelMapper.map(h, HotelDto.class))
                .collect(Collectors.toList());
    }

    // ── Reviews ───────────────────────────────────────────────────────────

    @Override
    public List<ReviewDto> getAllReviews() {
        log.info("SuperUser fetching ALL reviews");
        return reviewRepository.findAll()
                .stream()
                .map(r -> modelMapper.map(r, ReviewDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        log.info("SuperUser deleting review ID: {}", reviewId);
        if (!reviewRepository.existsById(reviewId)) {
            throw new ResourceNotFoundException("Review not found with ID: " + reviewId);
        }
        reviewRepository.deleteById(reviewId);
    }

    // ── Role & User Management ────────────────────────────────────────────

    @Override
    @Transactional
    public UserDto assignRole(Long userId, String roleName) {
        log.info("SuperUser assigning role [{}] to user ID: {}", roleName, userId);
        User user = findUserById(userId);
        Role role = Role.valueOf(roleName.toUpperCase());
        user.getRoles().add(role);
        userRepository.save(user);
        return modelMapper.map(user, UserDto.class);
    }

    @Override
    @Transactional
    public UserDto suspendUser(Long userId) {
        log.info("SuperUser suspending user ID: {}", userId);
        User user = findUserById(userId);
        user.setActive(false);
        userRepository.save(user);
        return modelMapper.map(user, UserDto.class);
    }

    @Override
    @Transactional
    public UserDto activateUser(Long userId) {
        log.info("SuperUser activating user ID: {}", userId);
        User user = findUserById(userId);
        user.setActive(true);
        userRepository.save(user);
        return modelMapper.map(user, UserDto.class);
    }

    // ── Dashboard / Users ─────────────────────────────────────────────────

    @Override
    public List<UserDto> getAllUsers() {
        log.info("SuperUser fetching all users");
        return userRepository.findAll()
                .stream()
                .map(u -> modelMapper.map(u, UserDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getUsersByRole(String roleName) {
        log.info("SuperUser fetching users with role [{}]", roleName);
        Role role = Role.valueOf(roleName.toUpperCase());
        return userRepository.findByRolesContaining(role)
                .stream()
                .map(u -> modelMapper.map(u, UserDto.class))
                .collect(Collectors.toList());
    }

    // ── Activity Logs ─────────────────────────────────────────────────────

    @Override
    public List<UserActivityLogDto> getUserActivityLogs(Long userId) {
        log.info("SuperUser fetching activity logs for user ID: {}", userId);
        findUserById(userId); // ensure user exists
        return activityLogRepository.findByUserIdOrderByTimestampDesc(userId)
                .stream()
                .map(log2 -> {
                    UserActivityLogDto dto = modelMapper.map(log2, UserActivityLogDto.class);
                    dto.setUserId(log2.getUser().getId());
                    dto.setUserEmail(log2.getUser().getEmail());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private Hotel findHotelById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hotel not found with ID: " + id));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + id));
    }
}