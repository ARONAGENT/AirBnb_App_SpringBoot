package com.majorproject.airbnbApp.recommendations;

import com.majorproject.airbnbApp.entities.Booking;
import com.majorproject.airbnbApp.entities.Review;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewEmbeddingService {

    private final VectorStore vectorStore;

    @Async
    public void embedReview(Review review) {
        try {
            String text = String.format(
                    "Hotel: %s in %s. Guest gave %d out of 5 stars. Review: %s",
                    review.getHotel().getName(),
                    review.getHotel().getCity(),
                    review.getRating(),
                    review.getComment() != null ? review.getComment() : "No comment"
            );

            Map<String, Object> metadata = Map.of(
                    "type",      "REVIEW",
                    "hotelId",   review.getHotel().getId().toString(),
                    "hotelName", review.getHotel().getName(),
                    "city",      review.getHotel().getCity(),
                    "rating",    review.getRating().toString(),
                    "reviewId",  review.getId().toString()
            );

            String docId = UUID.nameUUIDFromBytes(("review-" + review.getId()).getBytes()).toString();
            vectorStore.add(List.of(new Document(docId, text, metadata)));
            log.info("[Embedding] Review {} embedded for hotel {}", review.getId(), review.getHotel().getName());

        } catch (Exception e) {
            log.error("[Embedding] Failed to embed reviewId={}: {}", review.getId(), e.getMessage());
        }
    }

    @Async
    public void embedBooking(Booking booking) {
        try {
            String city     = booking.getHotel().getCity();
            String location = booking.getHotel().getContactInfo().getLocation();
            String name     = booking.getHotel().getName();
            String type     = booking.getRoom().getType();

            String text = String.format(
                    "User stayed at %s in %s, %s. Room type: %s. " +
                            "This user enjoys hotels in %s and prefers %s rooms.",
                    name, city, location, type, city, type
            );

            Map<String, Object> metadata = Map.of(
                    "type",      "BOOKING",
                    "userId",    booking.getUser().getId().toString(),
                    "hotelId",   booking.getHotel().getId().toString(),
                    "hotelName", name,
                    "city",      city,
                    "Location",  location != null ? location : "",
                    "roomType",  type
            );

            String docId = UUID.nameUUIDFromBytes(("booking-" + booking.getId()).getBytes()).toString();
            vectorStore.add(List.of(new Document(docId, text, metadata)));
            log.info("[Embedding] Booking {} embedded for userId={} hotel={}",
                    booking.getId(), booking.getUser().getId(), name);

        } catch (Exception e) {
            log.error("[Embedding] Failed to embed bookingId={}: {}", booking.getId(), e.getMessage());
        }
    }
}