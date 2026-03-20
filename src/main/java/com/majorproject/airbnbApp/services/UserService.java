package com.majorproject.airbnbApp.services;

import com.majorproject.airbnbApp.dtos.user.ProfileUpdateRequestDto;
import com.majorproject.airbnbApp.dtos.user.UserDto;
import com.majorproject.airbnbApp.entities.User;

public interface UserService {

    User getUserById(Long id);

    // userId passed explicitly — avoids SpEL/SecurityContext issues in @Cacheable
    UserDto getMyProfile(Long userId);

    void updateProfile(Long userId, ProfileUpdateRequestDto dto);

    User findByEmail(String email);

    User save(User userEntity);
}
