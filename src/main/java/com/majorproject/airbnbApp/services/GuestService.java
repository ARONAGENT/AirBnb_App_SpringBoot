package com.majorproject.airbnbApp.services;

import com.majorproject.airbnbApp.dtos.booking.GuestDto;

import java.util.List;

public interface GuestService {
    List<GuestDto> getAllGuests(Long userId);  // preferred — clean cache key
    List<GuestDto> getAllGuests();             // backward-compat
    GuestDto addNewGuest(GuestDto guestDto);
    GuestDto getGuestById(Long guestId);
    void updateGuest(Long guestId, GuestDto guestDto);
    void deleteGuest(Long guestId);
}
