package com.majorproject.airbnbApp.services.impl;

import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.UserActivityLog;
import com.majorproject.airbnbApp.entities.enums.ActivityType;
import com.majorproject.airbnbApp.repositories.UserActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserActivityLogService {

    private final UserActivityRepository activityLogRepository;

    /**
     * Call this anywhere you want to record user activity.
     * It runs @Async so it never slows down the main request.
     *
     * Example usage in AuthService:
     *   activityLogService.log(user, ActivityType.LOGIN, "Login from web", ipAddress);
     */
    @Async
    public void log(User user, ActivityType activityType, String description, String ipAddress) {
        UserActivityLog entry = UserActivityLog.builder()
                .user(user)
                .activityType(activityType)
                .description(description)
                .ipAddress(ipAddress)
                .build();
        activityLogRepository.save(entry);
    }

    // Convenience overload without IP
    @Async
    public void log(User user, ActivityType activityType, String description) {
        log(user, activityType, description, null);
    }
}
