package com.majorproject.airbnbApp.dtos.approval;

import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.roomAndInventory.RoomDto;
import lombok.Data;

import java.util.List;

/**
 * Enriched version of HotelActivationPayload returned in ApprovalRequestDto.payload
 * for HOTEL_ACTIVATION requests.
 *
 * This is what SuperAdmin sees in the pending approvals panel —
 * it carries the same hotel + rooms data that HotelApprovalRequestDto
 * used to provide as top-level fields.
 *
 * NOT stored in payloadJson — only built at read time inside toDto().
 */
@Data
public class EnrichedHotelActivationPayload {

    /** The hotel ID stored in payloadJson */
    private Long hotelId;

    /** Full hotel details — mapped fresh from DB at read time */
    private HotelDto hotel;

    /** All rooms for this hotel */
    private List<RoomDto> rooms;
}