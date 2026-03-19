package com.majorproject.airbnbApp.dtos.approval;

import lombok.Data;

/**
 * Payload stored in payloadJson for HOTEL_ACTIVATION requests.
 * Kept minimal — the hotel entity already holds all the data.
 */
@Data
public class HotelActivationPayload {
    private Long hotelId;
}
