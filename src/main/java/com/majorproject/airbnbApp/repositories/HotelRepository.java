package com.majorproject.airbnbApp.repositories;

import com.majorproject.airbnbApp.entities.Hotel;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.HotelStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel,Long> {
    List<Hotel> findByOwner(User user);
    List<Hotel> findByStatusOrderByCreatedAtAsc(HotelStatus status);
}
