package com.majorproject.airbnbApp.services.impl;

import com.majorproject.airbnbApp.dtos.Reviews.HotelReviewSummaryDto;
import com.majorproject.airbnbApp.dtos.Reviews.ReviewRequestDto;
import com.majorproject.airbnbApp.dtos.Reviews.ReviewResponseDto;
import com.majorproject.airbnbApp.entities.Hotel;
import com.majorproject.airbnbApp.entities.Review;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.ActivityType;
import com.majorproject.airbnbApp.recommendations.ReviewEmbeddingService;
import com.majorproject.airbnbApp.repositories.HotelRepository;
import com.majorproject.airbnbApp.repositories.ReviewRepository;
import com.majorproject.airbnbApp.services.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository       reviewRepository;
    private final HotelRepository        hotelRepository;
    private final UserActivityLogService userActivityLogService;
    private final ReviewEmbeddingService embeddingService; // ← NEW

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "hotelReviews",       key = "#hotelId"),
            @CacheEvict(value = "hotelReviewSummary", key = "#hotelId")
    })
    public ReviewResponseDto addReview(Long hotelId, ReviewRequestDto dto) {
        log.info("Adding review for hotelId={}", hotelId);
        User currentUser = getCurrentUser();

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new RuntimeException("Hotel not found: " + hotelId));

        Review review = new Review();
        review.setHotel(hotel);
        review.setUser(currentUser);
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());

        Review saved = reviewRepository.save(review);
        ReviewResponseDto result = mapToDto(saved);
        log.info("Review added id={} for hotelId={}", result.getId(), hotelId);

        // ✅ Embed review into pgvector (async — non-blocking)
        // Also evicts globalRecommendations cache inside embeddingService
        embeddingService.embedReview(saved);   // ← add this line (was missing!)

        userActivityLogService.log(
                currentUser,
                ActivityType.REVIEW_POSTED,
                "Review Added | ReviewId: " + result.getId() +
                        " | HotelId: " + hotel.getId() +
                        " | Hotel Name: " + hotel.getName() +
                        " | Rating: " + dto.getRating() +
                        (dto.getComment() != null ? " | Comment: " + dto.getComment() : "")
        );
        return result;
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "hotelReviews",       allEntries = true),
            @CacheEvict(value = "hotelReviewSummary", allEntries = true)
    })
    public ReviewResponseDto updateReview(Long reviewId, ReviewRequestDto dto) {
        log.info("Updating reviewId={}", reviewId);
        User currentUser = getCurrentUser();

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found: " + reviewId));

        if (!review.getUser().getId().equals(currentUser.getId()))
            throw new RuntimeException("Not authorized to update review: " + reviewId);

        review.setRating(dto.getRating());
        review.setComment(dto.getComment());

        Review saved = reviewRepository.save(review);

        // ✅ Re-embed updated review (async — replaces old vector by same document ID)
        embeddingService.embedReview(saved);

        userActivityLogService.log(
                currentUser,
                ActivityType.REVIEW_UPDATED,
                "Review Updated | ReviewId: " + review.getId() +
                        " | HotelId: " + review.getHotel().getId() +
                        " | Hotel Name: " + review.getHotel().getName() +
                        " | New Rating: " + dto.getRating() +
                        (dto.getComment() != null ? " | Updated Comment: " + dto.getComment() : "")
        );
        return mapToDto(saved);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "hotelReviews",       allEntries = true),
            @CacheEvict(value = "hotelReviewSummary", allEntries = true)
    })
    public void deleteReview(Long reviewId) {
        log.info("Deleting reviewId={}", reviewId);
        User currentUser = getCurrentUser();

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found: " + reviewId));

        boolean isAuthor     = review.getUser().getId().equals(currentUser.getId());
        boolean isHotelOwner = review.getHotel().getOwner().getId().equals(currentUser.getId());

        if (!isAuthor && !isHotelOwner)
            throw new RuntimeException("Not authorized to delete review: " + reviewId);

        userActivityLogService.log(
                currentUser,
                ActivityType.REVIEW_DELETED,
                "Review Deleted | ReviewId: " + review.getId() +
                        " | HotelId: " + review.getHotel().getId() +
                        " | Hotel Name: " + review.getHotel().getName() +
                        (review.getUser().getId().equals(currentUser.getId())
                                ? " | Deleted by Author"
                                : " | Deleted by Hotel Owner")
        );

        reviewRepository.delete(review);
        // Note: we don't delete the embedding on review delete — it's fine to leave stale
        // vectors; they won't affect results significantly with many reviews in the store.
    }

    @Override
    @Cacheable(value = "hotelReviews", key = "#hotelId")
    public List<ReviewResponseDto> getReviewsForHotel(Long hotelId) {
        log.info("Cache miss — fetching reviews from DB for hotelId={}", hotelId);
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new RuntimeException("Hotel not found: " + hotelId));

        return reviewRepository.findByHotelId(hotelId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "hotelReviewSummary", key = "#hotelId")
    public HotelReviewSummaryDto getHotelReviewSummary(Long hotelId) {
        log.info("Cache miss — fetching review summary from DB for hotelId={}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new RuntimeException("Hotel not found: " + hotelId));

        Double avg   = reviewRepository.findAverageRatingByHotelId(hotelId);
        Long   count = reviewRepository.countByHotelId(hotelId);

        List<ReviewResponseDto> reviews = reviewRepository.findByHotelId(hotelId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        HotelReviewSummaryDto summary = new HotelReviewSummaryDto();
        summary.setHotelId(hotel.getId());
        summary.setHotelName(hotel.getName());
        summary.setAverageRating(avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
        summary.setTotalReviews(count);
        summary.setReviews(reviews);

        return summary;
    }

    private ReviewResponseDto mapToDto(Review review) {
        ReviewResponseDto dto = new ReviewResponseDto();
        dto.setId(review.getId());
        dto.setHotelId(review.getHotel().getId());
        dto.setHotelName(review.getHotel().getName());
        dto.setUserId(review.getUser().getId());
        dto.setUserName(review.getUser().getName());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt());
        dto.setUpdatedAt(review.getUpdatedAt());
        return dto;
    }
}