package com.majorproject.airbnbApp.dtos.user;

import com.majorproject.airbnbApp.entities.enums.ActivityType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserActivityLogDto {

    private Long id;

    // Who performed the action
    private Long userId;
    private String userName;
    private String userEmail;

    // What they did
    private ActivityType activityType;  // LOGIN, LOGOUT, BOOKING_CREATED, etc.
    private String description;         // e.g. "Booked hotel Grand Meridian"

    // Optional — where from
    private String ipAddress;

    private LocalDateTime timestamp;
}
