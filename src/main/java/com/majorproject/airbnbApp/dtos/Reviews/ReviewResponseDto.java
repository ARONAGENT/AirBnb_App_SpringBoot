package com.majorproject.airbnbApp.dtos.Reviews;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ReviewResponseDto implements Serializable {
    private Long id;
    private Long hotelId;
    private String hotelName;
    private Long userId;        // was guestId
    private String userName;    // was guestName
    private Integer rating;
    private String comment;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
