package com.majorproject.airbnbApp.dtos;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecommendationDto implements Serializable {

    // Engine 1 — global top hotels ranked by review sentiment
    private List<HotelRecommendationItem> topHotels;

    // Engine 2 — personalised message for this specific user
    // null if user has no booking history yet
    private String personalMessage;

    // Engine 2 — hotels suggested based on user's past bookings
    private List<HotelRecommendationItem> personalSuggestions;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HotelRecommendationItem implements Serializable {
        private Long         hotelId;
        private String       hotelName;
        private String       city;
        private String       location;
        private Double       sentimentScore;  // 0.0 – 1.0
        private String       reasonSnippet;   // "Guests love the rooftop views"
        private List<String> imageUrls;
    }
    // ── Internal record used by RecommendationService ─────────────────────────
    // Not serialized to Redis — only used inside the service layer
    public record PersonalResult(
            String message,
            List<HotelRecommendationItem> suggestions
    ) {}
}