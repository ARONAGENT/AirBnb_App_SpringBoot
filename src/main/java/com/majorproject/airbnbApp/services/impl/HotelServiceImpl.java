package com.majorproject.airbnbApp.services.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.majorproject.airbnbApp.dtos.approval.ApprovalRequestDto;
import com.majorproject.airbnbApp.dtos.approval.HotelActivationPayload;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelInfoDto;
import com.majorproject.airbnbApp.dtos.roomAndInventory.RoomDto;
import com.majorproject.airbnbApp.entities.*;
import com.majorproject.airbnbApp.entities.enums.ActivityType;
import com.majorproject.airbnbApp.entities.enums.ApprovalStatus;
import com.majorproject.airbnbApp.entities.enums.HotelStatus;
import com.majorproject.airbnbApp.entities.enums.RequestType;
import com.majorproject.airbnbApp.exceptions.BadRequestException;
import com.majorproject.airbnbApp.exceptions.ResourceNotFoundException;
import com.majorproject.airbnbApp.exceptions.UnAuthorisedException;
import com.majorproject.airbnbApp.repositories.ApprovalRequestRepository;
import com.majorproject.airbnbApp.repositories.HotelRepository;
import com.majorproject.airbnbApp.repositories.RoomRepository;
import com.majorproject.airbnbApp.services.HotelService;
import com.majorproject.airbnbApp.services.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final ModelMapper modelMapper;
    private final InventoryService inventoryService;
    private final RoomRepository roomRepository;
    private final ApprovalRequestRepository approvalRequestRepository;
    private final ObjectMapper objectMapper;
    private final UserActivityLogService userActivityLogService;

    @Override
    public HotelDto createHotel(HotelDto hotelDto) {
        User user = getCurrentUser();
        Hotel hotel = modelMapper.map(hotelDto, Hotel.class);
        hotel.setOwner(user);
        hotel.setStatus(HotelStatus.DRAFT);

        // explicitly map policy dto → entity
        if (hotelDto.getPolicy() != null) {
            hotel.setPolicy(modelMapper.map(hotelDto.getPolicy(), HotelPolicy.class));
        }

        hotel = hotelRepository.save(hotel);
        userActivityLogService.log(
                user,
                ActivityType.HOTEL_CREATED,
                "Hotel Created | Name: " + hotel.getName() +
                        " | City: " + hotel.getCity() +
                        " | Status: DRAFT" +
                        " | Amenities: " + (hotel.getAmenities() != null ? hotel.getAmenities() : "N/A") +
                        " | Policy Added: " + (hotel.getPolicy() != null ? "YES" : "NO")
        );
        return modelMapper.map(hotel, HotelDto.class);
    }


    @Override
    public HotelDto getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found by ID: " + id));

        User user = getCurrentUser();

        if (!user.getId().equals(hotel.getOwner().getId())) {
            throw new UnAuthorisedException("This user does not own this hotel with id: " + id);
        }

        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public HotelDto updateHotelById(Long id, HotelDto hotelDto) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found by ID: " + id));

        User user = getCurrentUser();

        if (!user.getId().equals(hotel.getOwner().getId())) {
            throw new UnAuthorisedException("This user does not own this hotel with id: " + id);
        }

        modelMapper.map(hotelDto, hotel);
        hotel = hotelRepository.save(hotel);

        userActivityLogService.log(
                user,
                ActivityType.HOTEL_UPDATED,
                "Hotel Updated | HotelId: " + hotel.getId() +
                        " | Name: " + hotel.getName() +
                        " | City: " + hotel.getCity() +
                        " | Status: " + hotel.getStatus() +
                        " | Updated by Owner"
        );

        return modelMapper.map(hotel, HotelDto.class);
    }
    @Override
    @Transactional
    public void deleteHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found by ID: " + id));

        User user = getCurrentUser();

        if (!user.getId().equals(hotel.getOwner().getId())) {
            throw new UnAuthorisedException("This user does not own this hotel with id: " + id);
        }

        for (Room room : hotel.getRooms()) {
            inventoryService.deleteAllInventories(room);
            roomRepository.deleteById(room.getId());
        }

        hotelRepository.delete(hotel);
        userActivityLogService.log(
                user,
                ActivityType.HOTEL_DELETED,
                "Hotel Deleted | HotelId: " + hotel.getId() +
                        " | Name: " + hotel.getName() +
                        " | City: " + hotel.getCity() +
                        " | Total Rooms Deleted: " + (hotel.getRooms() != null ? hotel.getRooms().size() : 0)
        );
    }
    @Override
    @Transactional
    public ApprovalRequestDto activateHotel(Long id) {
        log.info("Manager requesting approval for hotel ID: {}", id);

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hotel not found with ID: " + id));

        User manager = getCurrentUser();

        // ── Ownership check ───────────────────────────────────────────
        if (!manager.getId().equals(hotel.getOwner().getId())) {
            throw new UnAuthorisedException(
                    "You do not own this hotel with ID: " + id);
        }

        // ── Pre-condition checks ──────────────────────────────────────
        if (hotel.getRooms() == null || hotel.getRooms().isEmpty()) {
            throw new BadRequestException(
                    "Hotel must have at least one room before requesting approval");
        }
        if (hotel.getPolicy() == null) {
            throw new BadRequestException(
                    "Hotel must have policies configured before requesting approval");
        }

        // ── Duplicate pending guard ───────────────────────────────────
        // Old:  existsByHotelAndStatus(hotel, PENDING)          ← HotelApprovalRequest
        // New:  existsByRequestedByAndRequestTypeAndStatus()    ← generic ApprovalRequest
        if (approvalRequestRepository.existsByRequestedByAndRequestTypeAndStatus(
                manager, RequestType.HOTEL_ACTIVATION, ApprovalStatus.PENDING)) {
            throw new BadRequestException(
                    "An approval request is already pending for this hotel. " +
                            "Please wait for SuperAdmin review.");
        }

        // ── Mark hotel as awaiting approval ──────────────────────────
        hotel.setStatus(HotelStatus.PENDING_APPROVAL);
        hotelRepository.save(hotel);

        // ── Build generic ApprovalRequest ────────────────────────────
        HotelActivationPayload payload = new HotelActivationPayload();
        payload.setHotelId(hotel.getId());

        ApprovalRequest request = ApprovalRequest.builder()
                .requestType(RequestType.HOTEL_ACTIVATION)
                .requestedBy(manager)
                .status(ApprovalStatus.PENDING)
                .payloadJson(serialize(payload))
                .build();

        request = approvalRequestRepository.save(request);

        log.info("Hotel [{}] submitted for approval via ApprovalRequest [{}]",
                id, request.getId());

        // ── Build response DTO ────────────────────────────────────────
        ApprovalRequestDto dto = new ApprovalRequestDto();
        dto.setId(request.getId());
        dto.setRequestType(request.getRequestType());
        dto.setStatus(request.getStatus());
        dto.setSubmittedAt(request.getSubmittedAt());
        dto.setRequestedById(manager.getId());
        dto.setRequestedByName(manager.getName());
        dto.setRequestedByEmail(manager.getEmail());
        dto.setPayload(payload);

        userActivityLogService.log(
                manager,
                ActivityType.HOTEL_ACTIVATION,
                "Hotel Activation Request | HotelId: " + hotel.getId() +
                        " | Hotel Name: " + hotel.getName() +
                        " | City: " + hotel.getCity() +
                        " | Total Rooms: " + (hotel.getRooms() != null ? hotel.getRooms().size() : 0) +
                        " | Requested by Owner"
        );

        return dto;
    }

    // ── Add this private helper to HotelServiceImpl if not already present ───────
    private String serialize(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize hotel activation payload", e);
        }
    }

    @Override
//    @Cacheable(value = "hotelInfo", key = "#hotelId")
    @Transactional
    public HotelInfoDto getHotelInfoById(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        List<RoomDto> rooms = hotel.getRooms()
                .stream()
                .map(room -> modelMapper.map(room, RoomDto.class))
                .toList();

        return new HotelInfoDto(modelMapper.map(hotel, HotelDto.class), rooms);
    }


    @Override
    public List<HotelDto> getAllHotels() {
        User user = getCurrentUser();

        return hotelRepository.findByOwner(user)
                .stream()
                .map(hotel -> modelMapper.map(hotel, HotelDto.class))
                .collect(Collectors.toList());
    }
}