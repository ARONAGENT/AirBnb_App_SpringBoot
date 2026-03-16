package com.majorproject.airbnbApp.services.impl;

import com.majorproject.airbnbApp.dtos.Reviews.ReviewDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelApprovalRequestDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelPolicyDto;
import com.majorproject.airbnbApp.dtos.roomAndInventory.RoomDto;
import com.majorproject.airbnbApp.dtos.user.UserActivityLogDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;
import com.majorproject.airbnbApp.entities.Hotel;
import com.majorproject.airbnbApp.entities.HotelApprovalRequest;
import com.majorproject.airbnbApp.entities.Room;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.ApprovalStatus;
import com.majorproject.airbnbApp.entities.enums.HotelStatus;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuperUserServiceImpl implements SuperUserService {

    private final HotelRepository          hotelRepository;
    private final UserRepository           userRepository;
    private final RoomRepository           roomRepository;
    private final ReviewRepository         reviewRepository;
    private final UserActivityRepository activityLogRepository;
    private final InventoryService         inventoryService;
    private final ModelMapper              modelMapper;
    private final HotelApprovalRequestRepository approvalRequestRepository;

    // ── Hotel Onboarding ──────────────────────────────────────────────────

    @Override
    public List<HotelApprovalRequestDto> getPendingHotels() {
        log.info("SuperUser fetching all PENDING approval requests");

        return approvalRequestRepository
                .findByStatusOrderBySubmittedAtAsc(ApprovalStatus.PENDING)
                .stream()
                .map(this::mapToApprovalRequestDto)
                .collect(Collectors.toList());
    }

    @Override
    public HotelApprovalRequestDto approveHotel(Long hotelId) {
        log.info("SuperUser approving request ID: {}", hotelId);

        HotelApprovalRequest request = findApprovalRequestById(hotelId);

        if (!ApprovalStatus.PENDING.equals(request.getStatus())) {
            throw new ResourceNotFoundException("Only PENDING requests can be approved");
        }

        // mark request approved
        request.setStatus(ApprovalStatus.APPROVED);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(getCurrentUser());

        // activate hotel + initialise inventory
        Hotel hotel = request.getHotel();
        hotel.setStatus(HotelStatus.ACTIVE);
        for (Room room : hotel.getRooms()) {
            inventoryService.initializedRoomForAYear(room);
        }

        hotelRepository.save(hotel);
        approvalRequestRepository.save(request);

        log.info("Hotel [{}] approved and now ACTIVE", hotel.getId());
        return mapToApprovalRequestDto(request);

    }

    @Override
    public HotelApprovalRequestDto rejectHotel(Long hotelId,String reason) {
        log.info("SuperUser rejecting request ID: {}", hotelId);

        HotelApprovalRequest request = findApprovalRequestById(hotelId);

        if (!ApprovalStatus.PENDING.equals(request.getStatus())) {
            throw new ResourceNotFoundException("Only PENDING requests can be rejected");
        }

        // mark request rejected with reason
        request.setStatus(ApprovalStatus.REJECTED);
        request.setRejectionReason(reason);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(getCurrentUser());

        // hotel goes back to REJECTED — manager can fix and resubmit
        request.getHotel().setStatus(HotelStatus.REJECTED);
        hotelRepository.save(request.getHotel());
        approvalRequestRepository.save(request);

        log.info("Hotel [{}] rejected — reason: {}", request.getHotel().getId(), reason);
        return mapToApprovalRequestDto(request);    }


    @Override
    @Transactional
    public void removeHotel(Long hotelId) {
        log.info("SuperUser removing hotel ID: {}", hotelId);

        Hotel hotel = findHotelById(hotelId);

        // clean up inventory and rooms before deleting the hotel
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

        // ensure user exists
        findUserById(userId);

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
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + id));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    private HotelApprovalRequest findApprovalRequestById(Long id) {
        return approvalRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Approval request not found with ID: " + id));
    }

    private HotelApprovalRequestDto mapToApprovalRequestDto(HotelApprovalRequest req) {
        Hotel hotel = req.getHotel();

        HotelApprovalRequestDto dto = new HotelApprovalRequestDto();
        dto.setRequestId(req.getId());
        dto.setStatus(req.getStatus());
        dto.setSubmittedAt(req.getSubmittedAt());
        dto.setReviewedAt(req.getReviewedAt());
        dto.setRejectionReason(req.getRejectionReason());

        if (req.getReviewedBy() != null) {
            dto.setReviewedByEmail(req.getReviewedBy().getEmail());
        }

        dto.setHotel(modelMapper.map(hotel, HotelDto.class));
        dto.setRooms(hotel.getRooms()
                .stream()
                .map(r -> modelMapper.map(r, RoomDto.class))
                .collect(Collectors.toList()));

        return dto;
    }
}