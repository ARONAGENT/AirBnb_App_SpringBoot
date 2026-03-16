package com.majorproject.airbnbApp.dtos.Reviews;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewDto {

    private Long id;

    // Hotel info
    private Long hotelId;
    private String hotelName;

    // Guest info
    private Long userId;
    private String userName;

    // Review content
    private Integer rating;       // 1–5
    private String comment;
    private List<String> imageUrls;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}