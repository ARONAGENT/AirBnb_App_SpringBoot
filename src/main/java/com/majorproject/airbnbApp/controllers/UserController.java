package com.majorproject.airbnbApp.controllers;

import com.majorproject.airbnbApp.dtos.*;
import com.majorproject.airbnbApp.dtos.booking.BookingDto;
import com.majorproject.airbnbApp.dtos.booking.GuestDto;
import com.majorproject.airbnbApp.dtos.user.ProfileUpdateRequestDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.services.AiService;
import com.majorproject.airbnbApp.services.BookingService;
import com.majorproject.airbnbApp.services.GuestService;
import com.majorproject.airbnbApp.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Tag(name = "User", description = "APIs for User")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService      userService;
    private final BookingService   bookingService;
    private final GuestService     guestService;
    private final AiService        aiService;

    @PostMapping("/chat")
    @Operation(summary = "Chat with Nova AI concierge")
    public ResponseEntity<MessageDto> chat(@RequestBody String message) {
        return ResponseEntity.ok(new MessageDto(aiService.askAi(message)));
    }

    @GetMapping("/start-booking-session")
    @Operation(
            summary = "Start a fresh booking session",
            description = """
                    Call once when the booking page opens.
                    Returns a sessionId — send it as X-Session-Id header on every /book-with-ai request.
                    Clears old booking memory so previous hotel/guest data never bleeds into new booking.
                    """
    )
    public ResponseEntity<Map<String, String>> startBookingSession() {
        String sessionId = aiService.startBookingSession();
        return ResponseEntity.ok(Map.of("sessionId", sessionId));
    }

    @PostMapping(value = "/book-with-ai", consumes = "text/plain")
    public ResponseEntity<MessageDto> bookWithAiNew(
            @RequestBody String message,
            @RequestHeader(value = "X-Session-Id", required = false) String incomingSessionId) {

        String sessionId = (incomingSessionId != null && !incomingSessionId.isBlank())
                ? incomingSessionId
                : UUID.randomUUID().toString();

        String reply = aiService.bookWithAi(message, sessionId);

        return ResponseEntity.ok()
                .header("X-Session-Id", sessionId)
                .body(new MessageDto(reply));
    }

    /**
     * Clear conversation history for a session (user clicks "Start over").
     */
//    @DeleteMapping("/book-with-ai/{sessionId}")
//    public ResponseEntity<Void> clearSession(@PathVariable String sessionId) {
//        aiService.clearSession(sessionId);
//        return ResponseEntity.noContent().build();
//    }
    @GetMapping("/profile")
    @Operation(summary = "Get my profile")
    public ResponseEntity<UserDto> getMyProfile() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(userService.getMyProfile(currentUser.getId()));
    }

    @PatchMapping("/profile")
    @Operation(summary = "Update user profile")
    public ResponseEntity<Void> updateProfile(@RequestBody ProfileUpdateRequestDto dto) {
        User currentUser = getCurrentUser();
        userService.updateProfile(currentUser.getId(), dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/myBookings")
    public ResponseEntity<List<BookingDto>> getMyBookings() {
        return ResponseEntity.ok(bookingService.getMyBookings());
    }

    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<BookingDto> getMyBookingsByID(@PathVariable Long bookingId) {
        return ResponseEntity.ok(bookingService.getMyBookingsById(bookingId));
    }

    @GetMapping("/guests")
    public ResponseEntity<List<GuestDto>> getAllGuests() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(guestService.getAllGuests(currentUser.getId()));
    }

    @GetMapping("/guests/{guestId}")
    public ResponseEntity<GuestDto> getGuestById(@PathVariable Long guestId) {
        return ResponseEntity.ok(guestService.getGuestById(guestId));
    }

    @PostMapping("/guests")
    public ResponseEntity<GuestDto> addNewGuest(@RequestBody GuestDto guestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guestService.addNewGuest(guestDto));
    }

    @PutMapping("/guests/{guestId}")
    public ResponseEntity<Void> updateGuest(@PathVariable Long guestId, @RequestBody GuestDto guestDto) {
        guestService.updateGuest(guestId, guestDto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/guests/{guestId}")
    public ResponseEntity<Void> deleteGuest(@PathVariable Long guestId) {
        guestService.deleteGuest(guestId);
        return ResponseEntity.noContent().build();
    }
}