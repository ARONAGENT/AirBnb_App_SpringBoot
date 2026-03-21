package com.majorproject.airbnbApp.repositories;

import com.majorproject.airbnbApp.entities.Booking;
import com.majorproject.airbnbApp.entities.Hotel;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
    Optional<Booking> findByPaymentSessionId(String sessionId);

    List<Booking> findByHotel(Hotel hotel);

    List<Booking> findByHotelAndCreatedAtBetween(Hotel hotel, LocalDateTime startDateTime, LocalDateTime endDateTime);

    List<Booking> findByUser(User user);
    List<Booking> findByBookingStatus(BookingStatus bookingStatus);

    List<Booking> findTop5ByUserOrderByCreatedAtDesc(User user);

    List<Booking> findByUserOrderByCreatedAtDesc(User user);

    long countByUserIdAndBookingStatus(Long userId, BookingStatus bookingStatus);

    @Query("SELECT b FROM Booking b JOIN FETCH b.hotel JOIN FETCH b.room JOIN FETCH b.user")
    List<Booking> findAllWithDetails();
}
