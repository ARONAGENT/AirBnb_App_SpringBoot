package com.majorproject.airbnbApp.tool;

import com.majorproject.airbnbApp.dtos.booking.BookingDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelPriceDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelSearchRequest;
import com.majorproject.airbnbApp.dtos.user.UserDto;

import com.majorproject.airbnbApp.dtos.xpdtos.LeaderboardResponseDto;
import com.majorproject.airbnbApp.dtos.xpdtos.PlaceVisitedDto;
import com.majorproject.airbnbApp.dtos.xpdtos.XpResponseDto;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.services.BookingService;
import com.majorproject.airbnbApp.services.InventoryService;
import com.majorproject.airbnbApp.services.UserService;
import com.majorproject.airbnbApp.services.XpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

/**
 * AI Tool functions exposed to Spring AI for tool-calling.
 * Automatically invoked by the LLM when relevant.
 *
 * Tool 1: getMyBookings       → all user bookings
 * Tool 2: getBookingById      → one booking by ID
 * Tool 3: getMyProfile        → user profile (name, email, gender, dob)
 * Tool 4: getMyXpProfile      → XP total + current level
 * Tool 5: getMyPlacesVisited  → places visited via confirmed bookings
 * Tool 6: getLeaderboard      → XP leaderboard ranked by criteria
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HotelAiTools {

    private final BookingService bookingService;
    private final UserService    userService;
    private final XpService      xpService;
    private final InventoryService inventoryService;
    // ─────────────────────────────────────────────
    // TOOL 1 — Latest Bookings
    // ─────────────────────────────────────────────

    @Tool(name = "getMyBookings",
            description = """
              Fetches all hotel bookings made by the currently logged-in user.
              Use this when the user asks about their bookings, reservations,
              upcoming stays, booking history, or check-in/check-out details.
              """)
    public List<BookingDto> getMyBookings() {
        log.info("[AI Tool] getMyBookings() called");
        List<BookingDto> bookings = bookingService.getMyBookings();
        log.info("[AI Tool] Returning {} bookings", bookings.size());
        return bookings;
    }

    // ─────────────────────────────────────────────
    // TOOL 2 — Booking by ID
    // ─────────────────────────────────────────────

    @Tool(name = "getBookingById",
            description = """
              Fetches a specific hotel booking by its booking ID.
              Use this when the user asks about a particular booking,
              provides a booking number, or wants details of one specific reservation.
              """)
    public BookingDto getBookingById(
            @ToolParam(description = "The unique numeric ID of the booking to retrieve") Long bookingId) {
        log.info("[AI Tool] getBookingById() called with id={}", bookingId);
        return bookingService.getMyBookingsById(bookingId);
    }

    // ─────────────────────────────────────────────
    // TOOL 3 — User Profile
    // ─────────────────────────────────────────────

    @Tool(name = "getMyProfile",
            description = """
              Fetches the currently logged-in user's profile information,
              including name, email, date of birth, and gender.
              Use this when the user asks about their account or personal details.
              """)
    public UserDto getMyProfile() {
        log.info("[AI Tool] getMyProfile() called");
        User currentUser = getCurrentUser();
        return userService.getMyProfile(currentUser.getId());
    }

    // ─────────────────────────────────────────────
    // TOOL 4 — XP Profile
    // ─────────────────────────────────────────────

    @Tool(name = "getMyXpProfile",
            description = """
              Fetches the currently logged-in user's XP profile,
              including total XP earned and their current level/tier.
              Use this when the user asks about their XP, points, level,
              loyalty tier, progression, rewards status, or rank.
              """)
    public XpResponseDto getMyXpProfile() {
        log.info("[AI Tool] getMyXpProfile() called");
        return xpService.getUserXpProfile();
    }

    // ─────────────────────────────────────────────
    // TOOL 5 — Places Visited
    // ─────────────────────────────────────────────

    @Tool(name = "getMyPlacesVisited",
            description = """
              Returns the list of places the user has visited based on their confirmed bookings.
              Use this when the user asks about where they have stayed, places they've been to,
              their travel history, visited cities, or past destinations.
              """)
    public List<PlaceVisitedDto> getMyPlacesVisited() {
        log.info("[AI Tool] getMyPlacesVisited() called");
        return xpService.getPlacesVisited();
    }

    // ─────────────────────────────────────────────
    // TOOL 6 — XP Leaderboard
    // ─────────────────────────────────────────────

    @Tool(name = "getLeaderboard",
            description = """
              Fetches the leaderboard of users ranked by XP or other criteria.
              Use this when the user asks about the leaderboard, top users, rankings,
              who has the most XP, or how they compare with other users.
              Supported sortBy values: "xp" (default).
              """)
    public LeaderboardResponseDto getLeaderboard(
            @ToolParam(description = "Sort criteria for the leaderboard. Use 'xp' to rank by XP points. Defaults to 'xp' if not specified.") String sortBy) {
        String sort = (sortBy == null || sortBy.isBlank()) ? "xp" : sortBy;
        log.info("[AI Tool] getLeaderboard() called with sortBy={}", sort);
        return xpService.getLeaderboard(sort);
    }
}