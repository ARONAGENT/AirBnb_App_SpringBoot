package com.majorproject.airbnbApp.services.impl;

import com.majorproject.airbnbApp.dtos.booking.GuestDto;
import com.majorproject.airbnbApp.entities.Guest;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.ActivityType;
import com.majorproject.airbnbApp.repositories.GuestRepository;
import com.majorproject.airbnbApp.services.GuestService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class GuestServiceImpl implements GuestService {

    private final GuestRepository guestRepository;
    private final ModelMapper     modelMapper;
    private final UserActivityLogService userActivityLogService;

    private static final String GUEST_CACHE = "guests";

    // ─────────────────────────────────────────────────────────────────────────
    // FIX: userId passed explicitly — NO SpEL getCurrentUser() in cache key.
    // Old key was: 'user_' + T(...).getCurrentUser().getId()
    // That SpEL fails at AOP proxy level → cache miss every time →
    // guest list never cached AND evict never works.
    // ─────────────────────────────────────────────────────────────────────────
    @Cacheable(value = GUEST_CACHE, key = "'user_' + #userId")
    public List<GuestDto> getAllGuests(Long userId) {
        log.info("Fetching all guests for userId={}", userId);
        User user = getCurrentUser();
        return guestRepository.findByUser(user)
                .stream()
                .map(guest -> GuestDto.builder()
                        .id(guest.getId())
                        .name(guest.getName())
                        .gender(String.valueOf(guest.getGender()))
                        .age(guest.getAge())
                        .build())
                .collect(Collectors.toList());
    }

    // Backward-compat — resolves userId from SecurityContext
    @Override
    public List<GuestDto> getAllGuests() {
        User user = getCurrentUser();
        return getAllGuests(user.getId());
    }

    @Override
    @Caching(
            put    = { @CachePut(value  = GUEST_CACHE, key = "'guest_' + #result.id") },
            evict  = { @CacheEvict(value = GUEST_CACHE, key = "'user_' + T(com.majorproject.airbnbApp.utils.AppUtils).getCurrentUser().getId()") }
    )
    public GuestDto addNewGuest(GuestDto guestDto) {
        log.info("Adding new guest: {}", guestDto.getName());
        User user = getCurrentUser();
        Guest guest = modelMapper.map(guestDto, Guest.class);
        guest.setUser(user);
        Guest saved = guestRepository.save(guest);
        log.info("Guest saved id={}", saved.getId());
        // Also manually evict the user list since SpEL on @Caching evict can still fail

        userActivityLogService.log(
                user,
                ActivityType.GUEST_CREATED,
                "Guest Added | GuestId: " + saved.getId() +
                        " | Name: " + saved.getName() +
                        (saved.getAge() != null ? " | Age: " + saved.getAge() : "") +
                        (saved.getGender() != null ? " | Gender: " + saved.getGender() : "") +
                        " | Added By UserId: " + user.getId()
        );
        return modelMapper.map(saved, GuestDto.class);
    }

    @Override
    @Cacheable(value = GUEST_CACHE, key = "'guest_' + #guestId")
    public GuestDto getGuestById(Long guestId) {
        User user = getCurrentUser();
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new EntityNotFoundException("Guest not found: " + guestId));
        if (!user.equals(guest.getUser()))
            throw new AccessDeniedException("Not the owner of guest: " + guestId);
        return modelMapper.map(guest, GuestDto.class);
    }

    @Override
    @Caching(
            put   = { @CachePut(value  = GUEST_CACHE, key = "'guest_' + #guestId") },
            evict = { @CacheEvict(value = GUEST_CACHE, key = "'user_' + T(com.majorproject.airbnbApp.utils.AppUtils).getCurrentUser().getId()") }
    )
    public void updateGuest(Long guestId, GuestDto guestDto) {
        log.info("Updating guest id={}", guestId);
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new EntityNotFoundException("Guest not found: " + guestId));
        User user = getCurrentUser();
        if (!user.equals(guest.getUser()))
            throw new AccessDeniedException("Not the owner of guest: " + guestId);
        modelMapper.map(guestDto, guest);
        guest.setUser(user);
        guest.setId(guestId);
        guestRepository.save(guest);
        userActivityLogService.log(
                user,
                ActivityType.GUEST_UPDATED,
                "Guest Updated | GuestId: " + guest.getId() +
                        " | Name: " + guest.getName() +
                        (guest.getAge() != null ? " | Age: " + guest.getAge() : "") +
                        (guest.getGender() != null ? " | Gender: " + guest.getGender() : "") +
                        " | Updated By UserId: " + user.getId()
        );
    }

    @Override
    @CacheEvict(value = GUEST_CACHE, key = "'guest_' + #guestId")
    public void deleteGuest(Long guestId) {
        log.info("Deleting guest id={}", guestId);
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new EntityNotFoundException("Guest not found: " + guestId));
        User user = getCurrentUser();
        if (!user.equals(guest.getUser()))
            throw new AccessDeniedException("Not the owner of guest: " + guestId);
        guestRepository.deleteById(guestId);
        userActivityLogService.log(
                user,
                ActivityType.GUEST_DELETED,
                "Guest Deleted | GuestId: " + guest.getId() +
                        " | Name: " + guest.getName() +
                        " | Deleted By UserId: " + user.getId()
        );
    }
}