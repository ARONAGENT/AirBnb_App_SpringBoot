package com.majorproject.airbnbApp.tool;

import com.majorproject.airbnbApp.dtos.booking.BookingRequest;
import com.majorproject.airbnbApp.dtos.hotel.HotelInfoDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelPriceDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelSearchRequest;
import com.majorproject.airbnbApp.dtos.roomAndInventory.RoomDto;
import com.majorproject.airbnbApp.entities.Guest;
import com.majorproject.airbnbApp.entities.enums.Gender;
import com.majorproject.airbnbApp.repositories.GuestRepository;
import com.majorproject.airbnbApp.services.BookingService;
import com.majorproject.airbnbApp.services.HotelService;
import com.majorproject.airbnbApp.services.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
public class BookingAiTools {

    private final InventoryService inventoryService;
    private final BookingService   bookingService;
    private final GuestRepository  guestRepository;
    private final HotelService hotelService;

    @Tool(description = "Search available hotels by city and dates. Returns numbered list with hotelId and price.")
    public String searchHotels(String city, String checkIn, String checkOut, int rooms) {
        try {
            HotelSearchRequest req = new HotelSearchRequest();
            req.setCity(city);
            req.setStartDate(LocalDate.parse(checkIn));
            req.setEndDate(LocalDate.parse(checkOut));
            req.setRoomsCount(rooms);
            req.setPage(0);
            req.setSize(8);

            List<HotelPriceDto> hotels = inventoryService.searchHotels(req).getContent();
            if (hotels.isEmpty()) return "No hotels found in " + city;

            StringBuilder sb = new StringBuilder("HOTEL_LIST\n");
            for (int i = 0; i < hotels.size(); i++) {
                HotelPriceDto h = hotels.get(i);
                sb.append("#").append(i + 1)
                        .append(" | ").append(h.getHotel().getName())
                        .append(" | ").append(h.getHotel().getCity())
                        .append(" | hotelId=").append(h.getHotel().getId())
                        .append(" | price=").append(h.getPrice())
                        .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            return "SEARCH_ERROR | " + e.getMessage();
        }
    }

    @Tool(description = "Get hotel details and all available room types by hotelId. Call ONLY when user asks to view rooms/details of a specific hotel from the search list.")
    public String getHotelInfo(Long hotelId) {
        try {
            HotelInfoDto info = hotelService.getHotelInfoById(hotelId);

            StringBuilder sb = new StringBuilder("HOTEL_INFO\n");
            sb.append("name=").append(info.getHotel().getName()).append("\n");
            sb.append("city=").append(info.getHotel().getCity()).append("\n");
            sb.append("contactInfo=").append(info.getHotel().getContactInfo()).append("\n");
            sb.append("ROOMS:\n");

            List<RoomDto> rooms = info.getRooms();
            for (int i = 0; i < rooms.size(); i++) {
                RoomDto r = rooms.get(i);
                sb.append("#").append(i + 1)
                        .append(" | roomId=").append(r.getId())
                        .append(" | type=").append(r.getType())
                        .append(" | price=").append(r.getBasePrice())
                        .append(" | capacity=").append(r.getCapacity())
                        .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            return "HOTEL_INFO_ERROR | " + e.getMessage();
        }
    }

    @Tool(description = "Reserve a hotel room. Use EXACT hotelId and roomId. Returns SESSION_BOOKING_ID.")
    public String initBooking(Long hotelId, Long roomId, String checkIn, String checkOut, int rooms) {
        try {
            BookingRequest req = new BookingRequest();
            req.setHotelId(hotelId);
            req.setRoomId(roomId);
            req.setCheckInDate(LocalDate.parse(checkIn));
            req.setCheckOutDate(LocalDate.parse(checkOut));
            req.setRoomsCount(rooms);

            var dto = bookingService.initializedBooking(req);
            return "BOOKING_SUCCESS | SESSION_BOOKING_ID=" + dto.getId()
                    + " | hotel=" + dto.getHotelName()
                    + " | amount=" + dto.getAmount()
                    + " | checkIn=" + dto.getCheckInDate()
                    + " | checkOut=" + dto.getCheckOutDate();
        } catch (Exception e) {
            return "BOOKING_ERROR | " + e.getMessage();
        }
    }

    @Tool(description = "Get current user's saved guests as a numbered list. Call right after initBooking succeeds.")
    public String getMyGuests() {
        try {
            List<Guest> guests = guestRepository.findByUser(getCurrentUser());
            if (guests.isEmpty()) return "GUEST_LIST | none — ask user for name, age, gender to add new guest.";

            StringBuilder sb = new StringBuilder("GUEST_LIST\n");
            for (int i = 0; i < guests.size(); i++)
                sb.append("#").append(i + 1)
                        .append(" | ").append(guests.get(i).getName())
                        .append(" | age=").append(guests.get(i).getAge())
                        .append(" | ").append(guests.get(i).getGender()).append("\n");
            return sb.toString();
        } catch (Exception e) {
            return "GUEST_LIST_ERROR | " + e.getMessage();
        }
    }

    @Tool(description = "Save a new guest to the user's profile. Call when guest name is not in the saved list.")
    public String addNewGuest(String name, int age, String gender) {
        try {
            Guest guest = new Guest();
            guest.setName(name);
            guest.setAge(age);
            guest.setGender(Gender.valueOf(gender.toUpperCase()));
            guest.setUser(getCurrentUser());
            guestRepository.save(guest);
            long pos = guestRepository.countByUser(getCurrentUser());
            return "NEW_GUEST_ADDED | position=" + pos + " | name=" + name;
        } catch (Exception e) {
            return "GUEST_ADD_ERROR | " + e.getMessage();
        }
    }

    @Tool(description = "Add guests to booking by POSITION NUMBERS from getMyGuests. Pass SESSION_BOOKING_ID from initBooking.")
    public String addGuestToBooking(Long sessionBookingId, List<Integer> positionNumbers) {
        try {
            List<Guest> all = guestRepository.findByUser(getCurrentUser());
            List<Long> ids = positionNumbers.stream()
                    .map(p -> all.get(p - 1).getId())
                    .collect(Collectors.toList());
            bookingService.addGuests(sessionBookingId, ids);
            String names = positionNumbers.stream()
                    .map(p -> all.get(p - 1).getName())
                    .collect(Collectors.joining(", "));
            return "GUESTS_ADDED | bookingId=" + sessionBookingId + " | guests=" + names;
        } catch (Exception e) {
            return "GUESTS_ERROR | " + e.getMessage();
        }
    }

    @Tool(description = "Generate Stripe payment URL. Call ONLY after guests added AND user confirms payment. Pass SESSION_BOOKING_ID.")
    public String initiatePayment(Long sessionBookingId) {
        try {
            return bookingService.initiatePayments(sessionBookingId);
        } catch (Exception e) {
            return "PAYMENT_ERROR | " + e.getMessage();
        }
    }
}