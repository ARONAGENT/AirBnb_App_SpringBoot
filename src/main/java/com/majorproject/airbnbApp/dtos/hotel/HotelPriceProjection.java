package com.majorproject.airbnbApp.dtos.hotel;

import com.majorproject.airbnbApp.entities.enums.HotelStatus;

public interface HotelPriceProjection {
    Long getId();
    String getName();
    String getCity();
    String[] getPhotos();
    String[] getAmenities();
    HotelStatus getActive();
    Double getAvgPrice();
}
