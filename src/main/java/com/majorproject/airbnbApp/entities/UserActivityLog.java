package com.majorproject.airbnbApp.entities;

import com.majorproject.airbnbApp.entities.enums.ActivityType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_activity_log")
public class UserActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Which user performed this action
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // LOGIN, LOGOUT, BOOKING_CREATED, REVIEW_POSTED, etc.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType activityType;

    // Optional extra detail e.g. "Booked hotel #5"
    private String description;

    // IP address of the request (optional, useful for security audit)
    private String ipAddress;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    public void prePersist() {
        this.timestamp = LocalDateTime.now();
    }
}