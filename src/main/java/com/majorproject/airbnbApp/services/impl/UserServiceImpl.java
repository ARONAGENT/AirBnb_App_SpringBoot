package com.majorproject.airbnbApp.services.impl;

import com.majorproject.airbnbApp.dtos.user.ProfileUpdateRequestDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.ActivityType;
import com.majorproject.airbnbApp.exceptions.ResourceNotFoundException;
import com.majorproject.airbnbApp.repositories.UserRepository;
import com.majorproject.airbnbApp.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService, UserDetailsService {

    private static final String USER_CACHE = "users";

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final UserActivityLogService userActivityLogService;

    // ─────────────────────────────────────────────────────────────────────────
    // getUserById — removed @Cacheable intentionally.
    //
    // NEVER cache JPA entities (@Entity objects). They contain Hibernate proxies,
    // lazy-loaded collections, and internal state that cannot be serialized to
    // Redis/cache properly. Cache DTOs only.
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public User getUserById(Long id) {
        log.info("Fetching user by id: {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found by id: " + id));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getMyProfile — caches UserDto (safe, plain POJO)
    //
    // FIX: Use #root.target to avoid calling getCurrentUser() inside SpEL.
    // SpEL @Cacheable key expressions run in a different context and can fail
    // when SecurityContextHolder isn't available at key-resolution time.
    // Simple numeric userId as key is clean and fast.
    // ─────────────────────────────────────────────────────────────────────────
    @Override
//    @Cacheable(value = USER_CACHE, key = "'profile_' + #userId")
    public UserDto getMyProfile(Long userId) {
        log.info("Getting profile for user id: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        UserDto userDto = modelMapper.map(user, UserDto.class);
        log.info("Profile mapped to DTO for user id: {}", userId);
        return userDto;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // updateProfile — evicts the profile cache for this user
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
//    @CacheEvict(value = USER_CACHE, key = "'profile_' + #userId")
    public void updateProfile(Long userId, ProfileUpdateRequestDto dto) {
        log.info("Updating profile for user id: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (dto.getName() != null)        user.setName(dto.getName());
        if (dto.getDateOfBirth() != null) user.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getGender() != null)      user.setGender(dto.getGender());

        userRepository.save(user);
        log.info("Profile saved for user id: {}", userId);
        userActivityLogService.log(
                user,
                ActivityType.PROFILE_UPDATED,
                "Profile Updated | UserId: " + user.getId() +
                        " | Name: " + user.getName() +
                        (dto.getDateOfBirth() != null ? " | DOB Updated" : "") +
                        (dto.getGender() != null ? " | Gender Updated to: " + user.getGender() : "")
        );
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    @Override
    public User save(User userEntity) {
        return userRepository.save(userEntity);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Loading user by email: {}", username);
        return userRepository.findByEmail(username).orElse(null);
    }
}