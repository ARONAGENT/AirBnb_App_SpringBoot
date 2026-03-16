package com.majorproject.airbnbApp.repositories;

import com.majorproject.airbnbApp.entities.Hotel;
import com.majorproject.airbnbApp.entities.HotelApprovalRequest;
import com.majorproject.airbnbApp.entities.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HotelApprovalRequestRepository extends JpaRepository<HotelApprovalRequest,Long> {

    List<HotelApprovalRequest> findByStatusOrderBySubmittedAtAsc(ApprovalStatus status);

    Optional<HotelApprovalRequest> findByHotelAndStatus(Hotel hotel, ApprovalStatus status);

    boolean existsByHotelAndStatus(Hotel hotel, ApprovalStatus status);
}
