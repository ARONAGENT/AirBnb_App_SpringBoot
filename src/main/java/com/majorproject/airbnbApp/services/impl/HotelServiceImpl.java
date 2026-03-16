package com.majorproject.airbnbApp.services.impl;

import com.majorproject.airbnbApp.dtos.hotel.HotelApprovalRequestDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelInfoDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelPolicyDto;
import com.majorproject.airbnbApp.dtos.roomAndInventory.RoomDto;
import com.majorproject.airbnbApp.entities.*;
import com.majorproject.airbnbApp.entities.enums.ApprovalStatus;
import com.majorproject.airbnbApp.entities.enums.HotelStatus;
import com.majorproject.airbnbApp.exceptions.ResourceNotFoundException;
import com.majorproject.airbnbApp.exceptions.UnAuthorisedException;
import com.majorproject.airbnbApp.repositories.HotelApprovalRequestRepository;
import com.majorproject.airbnbApp.repositories.HotelRepository;
import com.majorproject.airbnbApp.repositories.RoomRepository;
import com.majorproject.airbnbApp.services.HotelService;
import com.majorproject.airbnbApp.services.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.ValidationException;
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
    private final HotelApprovalRequestRepository approvalRequestRepository;
    private final RoomRepository roomRepository;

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
    }

    @Override
    @Transactional
    public HotelApprovalRequestDto activateHotel(Long id) {
        log.info("Manager requesting approval for hotel ID: {}", id);

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + id));

        User manager = getCurrentUser();

        if (!manager.getId().equals(hotel.getOwner().getId())) {
            throw new UnAuthorisedException("You do not own this hotel with ID: " + id);
        }

        if (hotel.getRooms() == null || hotel.getRooms().isEmpty()) {
            throw new ResourceNotFoundException("Hotel must have at least one room before requesting approval");
        }

        if (hotel.getPolicy() == null) {
            throw new ResourceNotFoundException("Hotel must have policies configured before requesting approval");
        }

        if (approvalRequestRepository.existsByHotelAndStatus(hotel, ApprovalStatus.PENDING)) {
            throw new ResourceNotFoundException("An approval request is already pending for this hotel");
        }

        hotel.setStatus(HotelStatus.PENDING_APPROVAL);
        hotelRepository.save(hotel);

        HotelApprovalRequest request = new HotelApprovalRequest();
        request.setHotel(hotel);
        request.setStatus(ApprovalStatus.PENDING);
        request = approvalRequestRepository.save(request);  // capture saved instance to get generated ID

        log.info("Hotel [{}] submitted for approval successfully", id);

        // build a clean response for the manager
        HotelApprovalRequestDto dto = new HotelApprovalRequestDto();
        dto.setRequestId(request.getId());
        dto.setStatus(request.getStatus());
        dto.setSubmittedAt(request.getSubmittedAt());
        dto.setHotel(modelMapper.map(hotel, HotelDto.class));
        dto.setRooms(hotel.getRooms()
                .stream()
                .map(r -> modelMapper.map(r, RoomDto.class))
                .collect(Collectors.toList()));

        return dto;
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