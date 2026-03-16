package com.majorproject.airbnbApp.dtos.hotel;

import com.majorproject.airbnbApp.dtos.roomAndInventory.RoomDto;
import com.majorproject.airbnbApp.entities.enums.ApprovalStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class HotelApprovalRequestDto {
    private Long requestId;
    private ApprovalStatus status;
    private LocalDateTime submittedAt;

    // Full hotel snapshot
    private HotelDto hotel;          // name, city, address, amenities
    private List<RoomDto> rooms;     // type, price, maxOccupancy, roomRules

    // Filled on rejection
    private String rejectionReason;
    private LocalDateTime reviewedAt;
    private String reviewedByEmail;
}
