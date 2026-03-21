package com.majorproject.airbnbApp.services.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.majorproject.airbnbApp.dtos.booking.BookingDto;
import com.majorproject.airbnbApp.dtos.booking.BookingRequest;
import com.majorproject.airbnbApp.dtos.booking.GuestDto;
import com.majorproject.airbnbApp.dtos.hotel.HotelReportDto;
import com.majorproject.airbnbApp.dtos.xpdtos.XpResponseDto;
import com.majorproject.airbnbApp.entities.*;
import com.majorproject.airbnbApp.entities.enums.ActivityType;
import com.majorproject.airbnbApp.entities.enums.BookingStatus;
import com.majorproject.airbnbApp.exceptions.ResourceNotFoundException;
import com.majorproject.airbnbApp.exceptions.UnAuthorisedException;
import com.majorproject.airbnbApp.notification.EmailService;
import com.majorproject.airbnbApp.recommendations.ReviewEmbeddingService;
import com.majorproject.airbnbApp.repositories.*;
import com.majorproject.airbnbApp.services.BookingService;
import com.majorproject.airbnbApp.services.CheckoutService;
import com.majorproject.airbnbApp.services.XpService;
import com.majorproject.airbnbApp.strategy.PricingService;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    @Value("${frontend.url}")
    private String frontendUrl;

    private final BookingRepository      bookingRepository;
    private final HotelRepository        hotelRepository;
    private final RoomRepository         roomRepository;
    private final InventoryRepository    inventoryRepository;
    private final ModelMapper            modelMapper;
    private final GuestRepository        guestRepository;
    private final CheckoutService        checkoutService;
    private final PricingService         pricingService;
    private final XpService              xpService;
    private final UserActivityLogService activityLogService;
    private  final EmailService emailService;// ← NEW
    private final ReviewEmbeddingService embeddingService;


    private static final String BOOKING_CACHE = "bookings";
    @Override
    @Transactional
    @CacheEvict(value = BOOKING_CACHE, allEntries = true)
    public BookingDto initializedBooking(BookingRequest bookingRequest) {
        log.info("Initializing booking for hotel={} room={} dates={} to {}",
                bookingRequest.getHotelId(), bookingRequest.getRoomId(),
                bookingRequest.getCheckInDate(), bookingRequest.getCheckOutDate());

        Hotel hotel = hotelRepository.findById(bookingRequest.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hotel not found: " + bookingRequest.getHotelId()));

        Room room = roomRepository.findById(bookingRequest.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room not found: " + bookingRequest.getRoomId()));

        List<Inventory> inventoryList = inventoryRepository.findAndLockAvailableInventory(
                room.getId(),
                bookingRequest.getCheckInDate(),
                bookingRequest.getCheckOutDate(),
                bookingRequest.getRoomsCount());

        inventoryRepository.initBooking(
                room.getId(),
                bookingRequest.getCheckInDate(),
                bookingRequest.getCheckOutDate(),
                bookingRequest.getRoomsCount());

        BigDecimal priceForOneRoom = pricingService.calculateTotalPrice(inventoryList);
        BigDecimal totalPrice      = priceForOneRoom.multiply(
                BigDecimal.valueOf(bookingRequest.getRoomsCount()));

        User user = getCurrentUser();

        Booking booking = Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .checkInDate(bookingRequest.getCheckInDate())
                .checkOutDate(bookingRequest.getCheckOutDate())
                .user(user)
                .roomCount(bookingRequest.getRoomsCount())
                .amount(totalPrice)
                .build();

        bookingRepository.save(booking);
        log.info("Booking created id={} amount={}", booking.getId(), totalPrice);

        // ── Activity log: booking reserved ──────────────────────────────────
        activityLogService.log(
                user,
                ActivityType.BOOKING_CREATED,
                String.format("Booking #%d created for hotel '%s' (%s → %s), %d room(s). Status: RESERVED",
                        booking.getId(),
                        hotel.getName(),
                        bookingRequest.getCheckInDate(),
                        bookingRequest.getCheckOutDate(),
                        bookingRequest.getRoomsCount())
        );

        BookingDto dto = modelMapper.map(booking, BookingDto.class);
        dto.setHotelName(hotel.getName());

        log.info("[BookingService] hotelName={} mapped for bookingId={}",
                hotel.getName(), booking.getId());

        return dto;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // addGuests
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    @CacheEvict(value = BOOKING_CACHE, allEntries = true)
    public BookingDto addGuests(Long bookingId, List<Long> guestIdList) {
        log.info("Adding guests to bookingId={}", bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + bookingId));

        User user = getCurrentUser();

        if (!user.equals(booking.getUser()))
            throw new UnAuthorisedException(
                    "Booking does not belong to user: " + user.getId());

        if (hasBookingExpired(booking))
            throw new IllegalStateException("Booking has already expired");

        if (booking.getBookingStatus() != BookingStatus.RESERVED)
            throw new IllegalStateException("Booking is not in RESERVED state");

        for (Long guestId : guestIdList) {
            Guest guest = guestRepository.findById(guestId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Guest not found: " + guestId));
            booking.getGuests().add(guest);
        }

        booking.setBookingStatus(BookingStatus.GUEST_ADDED);
        booking = bookingRepository.save(booking);

        // ── Activity log: guests added ───────────────────────────────────────
        activityLogService.log(
                user,
                ActivityType.BOOKING_CREATED,
                String.format("Booking #%d — %d guest(s) added. Status: GUEST_ADDED",
                        bookingId, guestIdList.size())
        );

        return modelMapper.map(booking, BookingDto.class);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // initiatePayments
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    @CacheEvict(value = BOOKING_CACHE, allEntries = true)
    public String initiatePayments(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + bookingId));

        User user = getCurrentUser();

        if (!user.equals(booking.getUser()))
            throw new UnAuthorisedException(
                    "Booking does not belong to user: " + user.getId());

        if (hasBookingExpired(booking))
            throw new IllegalStateException("Booking has already expired");

        String sessionUrl = checkoutService.getCheckOutSession(
                booking,
                frontendUrl + "/payments/success?bookingId=" + bookingId,
                frontendUrl + "/payments/failure?bookingId=" + bookingId
        );

        String stripeSessionId = extractStripeSessionId(sessionUrl);
        if (stripeSessionId != null) {
            booking.setPaymentSessionId(stripeSessionId);
            log.info("Updated paymentSessionId for bookingId={} sessionId={}",
                    bookingId, stripeSessionId);
        }

        booking.setBookingStatus(BookingStatus.PAYMENT_PENDING);
        bookingRepository.save(booking);

        // ── Activity log: payment initiated ─────────────────────────────────
        activityLogService.log(
                user,
                ActivityType.BOOKING_CREATED,
                String.format("Booking #%d — Stripe session created. Status: PAYMENT_PENDING",
                        bookingId)
        );

        log.info("Stripe session created for bookingId={}", bookingId);
        return sessionUrl;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // capturePayment  (Stripe webhook — no security context here)
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    @CacheEvict(value = BOOKING_CACHE, allEntries = true)
    public void capturePayment(Event event) {
        if (!"checkout.session.completed".equals(event.getType())) {
            log.warn("Unhandled Stripe event: {}", event.getType());
            return;
        }

        Session session = retrieveSessionFromEvent(event);
        if (session == null) return;

        Booking booking = bookingRepository.findByPaymentSessionId(session.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found for session: " + session.getId()));

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        inventoryRepository.findAndLockReservedInventory(
                booking.getRoom().getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomCount());

        inventoryRepository.confirmBooking(
                booking.getRoom().getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomCount());

        // ── Activity log: booking confirmed ─────────────────────────────────
        // Note: no SecurityContext in webhook thread — user comes from the booking entity
        activityLogService.log(
                booking.getUser(),
                ActivityType.BOOKING_CREATED,
                String.format("Booking #%d CONFIRMED via Stripe. Hotel: '%s', Amount: %s",
                        booking.getId(),
                        booking.getHotel().getName(),
                        booking.getAmount())
        );

        // ✅ Force-load guests while session is still open, then send email
        Set<Guest> loadedGuests = new java.util.HashSet<>(booking.getGuests());
        booking.setGuests(loadedGuests);
        emailService.sendBookingConfirmationEmail(booking);

        embeddingService.embedBooking(booking);


        try {
            XpResponseDto xp = xpService.awardBookingXp(
                    booking.getUser().getId(),
                    booking.getHotel().getCity(),
                    booking.getHotel().getName());
            log.info("XP awarded userId={} xp={} level={} leveledUp={}",
                    booking.getUser().getId(),
                    xp.getXpEarned(), xp.getLevel(), xp.isLeveledUp());
        } catch (Exception e) {
            log.error("XP award failed for bookingId={}: {}", booking.getId(), e.getMessage());
        }

        log.info("Booking CONFIRMED id={}", booking.getId());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // cancelBooking
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    @CacheEvict(value = BOOKING_CACHE, allEntries = true)
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + bookingId));

        User user = getCurrentUser();

        if (!user.equals(booking.getUser()))
            throw new UnAuthorisedException(
                    "Booking does not belong to user: " + user.getId());

        if (booking.getBookingStatus() != BookingStatus.CONFIRMED)
            throw new IllegalStateException("Only CONFIRMED bookings can be cancelled");

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        inventoryRepository.findAndLockReservedInventory(
                booking.getRoom().getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomCount());

        inventoryRepository.cancelBooking(
                booking.getRoom().getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomCount());

        // ── Activity log: booking cancelled ─────────────────────────────────
        activityLogService.log(
                user,
                ActivityType.BOOKING_CANCELLED,
                String.format("Booking #%d CANCELLED. Hotel: '%s' (%s → %s). Refund initiated.",
                        bookingId,
                        booking.getHotel().getName(),
                        booking.getCheckInDate(),
                        booking.getCheckOutDate())
        );

        try {
            Session session = Session.retrieve(booking.getPaymentSessionId());
            Refund.create(RefundCreateParams.builder()
                    .setPaymentIntent(session.getPaymentIntent())
                    .build());
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getMyBookings
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Cacheable(value = BOOKING_CACHE, key = "'myBookings_' + #root.target.getCurrentUser().getId()")
    public List<BookingDto> getMyBookings() {
        User user = getCurrentUser();
        log.info("Fetching bookings for userId={}", user.getId());

        return bookingRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(booking -> BookingDto.builder()
                        .id(booking.getId())
                        .bookingStatus(booking.getBookingStatus())
                        .createdAt(booking.getCreatedAt())
                        .updatedAt(booking.getUpdatedAt())
                        .amount(booking.getAmount())
                        .checkInDate(booking.getCheckInDate())
                        .checkOutDate(booking.getCheckOutDate())
                        .roomCount(booking.getRoomCount())
                        .hotelName(booking.getHotel().getName())
                        .hotelCity(booking.getHotel().getCity())
                        .roomType(booking.getRoom().getType())
                        .guests(booking.getGuests().stream()
                                .map(g -> GuestDto.builder()
                                        .id(g.getId())
                                        .name(g.getName())
                                        .gender(String.valueOf(g.getGender()))
                                        .age(g.getAge())
                                        .build())
                                .collect(Collectors.toSet()))
                        .build())
                .toList();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getMyBookingsById
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Cacheable(value = BOOKING_CACHE, key = "'booking_' + #id")
    public BookingDto getMyBookingsById(Long id) {
        log.info("Fetching booking id={}", id);
        User user = getCurrentUser();
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + id));
        if (!booking.getUser().getId().equals(user.getId()))
            throw new UnAuthorisedException("Not authorized to view booking: " + id);
        return modelMapper.map(booking, BookingDto.class);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getBookingStatus
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Cacheable(value = BOOKING_CACHE, key = "'status_' + #bookingId")
    public BookingStatus getBookingStatus(Long bookingId) {
        log.info("Fetching status for bookingId={}", bookingId);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + bookingId));
        User user = getCurrentUser();
        if (!user.equals(booking.getUser()))
            throw new UnAuthorisedException(
                    "Booking does not belong to user: " + user.getId());
        return booking.getBookingStatus();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getAllBookingsByHotelId
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Cacheable(value = BOOKING_CACHE, key = "'hotel_' + #hotelId")
    public List<BookingDto> getAllBookingsByHotelId(Long hotelId) {
        log.info("Fetching bookings for hotelId={}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hotel not found: " + hotelId));
        User user = getCurrentUser();
        if (!user.equals(hotel.getOwner()))
            throw new AccessDeniedException("Not the owner of hotel: " + hotelId);
        return bookingRepository.findByHotel(hotel)
                .stream()
                .map(b -> modelMapper.map(b, BookingDto.class))
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getHotelReport
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Cacheable(value = BOOKING_CACHE,
            key = "'report_' + #hotelId + '_' + #startDate + '_' + #endDate")
    public HotelReportDto getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate) {
        log.info("Generating report hotelId={} {} to {}", hotelId, startDate, endDate);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hotel not found: " + hotelId));
        User user = getCurrentUser();
        if (!user.equals(hotel.getOwner()))
            throw new AccessDeniedException("Not the owner of hotel: " + hotelId);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime   = endDate.atTime(LocalTime.MAX);

        List<Booking> bookings = bookingRepository
                .findByHotelAndCreatedAtBetween(hotel, startDateTime, endDateTime);

        long confirmed = bookings.stream()
                .filter(b -> b.getBookingStatus() == BookingStatus.CONFIRMED)
                .count();

        BigDecimal revenue = bookings.stream()
                .filter(b -> b.getBookingStatus() == BookingStatus.CONFIRMED)
                .map(Booking::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avg = confirmed == 0
                ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(confirmed), RoundingMode.HALF_UP);

        return new HotelReportDto(confirmed, revenue, avg);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private Session retrieveSessionFromEvent(Event event) {
        try {
            EventDataObjectDeserializer d = event.getDataObjectDeserializer();
            if (d.getObject().isPresent()) return (Session) d.getObject().get();
            String rawJson   = event.getData().getObject().toJson();
            String sessionId = new ObjectMapper().readTree(rawJson).get("id").asText();
            return Session.retrieve(sessionId);
        } catch (Exception e) {
            throw new ResourceNotFoundException("Failed to retrieve Stripe session");
        }
    }

    private String extractStripeSessionId(String stripeUrl) {
        if (stripeUrl == null) return null;
        try {
            String noFragment = stripeUrl.split("#")[0];
            String[] parts    = noFragment.split("/");
            for (int i = parts.length - 1; i >= 0; i--) {
                if (parts[i].startsWith("cs_test_") || parts[i].startsWith("cs_live_")) {
                    return parts[i];
                }
            }
        } catch (Exception e) {
            log.warn("Could not extract Stripe session ID from URL: {}", stripeUrl);
        }
        return null;
    }

    public boolean hasBookingExpired(Booking booking) {
        return booking.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }

    public User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}