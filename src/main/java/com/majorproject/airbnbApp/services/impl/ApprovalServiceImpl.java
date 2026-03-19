package com.majorproject.airbnbApp.services.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.majorproject.airbnbApp.dtos.approval.*;
import com.majorproject.airbnbApp.dtos.hotel.HotelDto;
import com.majorproject.airbnbApp.dtos.roomAndInventory.RoomDto;
import com.majorproject.airbnbApp.dtos.strategyDto.CustomStrategyRequestDto;
import com.majorproject.airbnbApp.entities.ApprovalRequest;
import com.majorproject.airbnbApp.entities.Hotel;
import com.majorproject.airbnbApp.entities.Room;
import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.*;
import com.majorproject.airbnbApp.exceptions.BadRequestException;
import com.majorproject.airbnbApp.exceptions.ResourceNotFoundException;
import com.majorproject.airbnbApp.exceptions.UnAuthorisedException;
import com.majorproject.airbnbApp.repositories.ApprovalRequestRepository;
import com.majorproject.airbnbApp.repositories.HotelRepository;
import com.majorproject.airbnbApp.repositories.UserRepository;
import com.majorproject.airbnbApp.services.ApprovalService;
import com.majorproject.airbnbApp.services.InventoryService;
import com.majorproject.airbnbApp.services.HotelPricingStrategyService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalServiceImpl implements ApprovalService {

    private final ApprovalRequestRepository approvalRepo;
    private final UserRepository            userRepository;
    private final HotelRepository           hotelRepository;
    private final InventoryService          inventoryService;
    private final HotelPricingStrategyService pricingStrategyService;
    private final ObjectMapper              objectMapper;
    private final ModelMapper              modelMapper;
    private final UserActivityLogService userActivityLogService;


    // ══════════════════════════════════════════════════════════════════════
    // APPLICANT ACTIONS
    // ══════════════════════════════════════════════════════════════════════

    @Override
    @Transactional
    public ApprovalRequestDto applyForManagerRole(ManagerRoleRequest request) {
        User applicant = getCurrentUser();
        log.info("User [{}] applying for HOTEL_MANAGER role", applicant.getEmail());

        // ── Guard: already a manager? ─────────────────────────────
        if (applicant.getRoles().contains(Role.HOTEL_MANAGER)) {
            throw new BadRequestException("You are already a Hotel Manager");
        }

        // ── Guard: duplicate pending request ──────────────────────
        if (approvalRepo.existsByRequestedByAndRequestTypeAndStatus(
                applicant, RequestType.MANAGER_ROLE_REQUEST, ApprovalStatus.PENDING)) {
            throw new BadRequestException(
                    "You already have a pending Manager Role request. " +
                            "Please wait for SuperAdmin review before submitting again.");
        }

        // ── Build payload ─────────────────────────────────────────
        ManagerRolePayload payload = new ManagerRolePayload();
        payload.setDocumentType(request.getDocumentType());
        payload.setDocumentLastFour(request.getDocumentLastFour());   // only last 4 — never full number
        payload.setDocumentImageUrl(request.getDocumentImageUrl());
        payload.setGender(request.getGender());
        payload.setDateOfBirth(request.getDateOfBirth());
        payload.setCity(request.getCity());
        payload.setState(request.getState());
        payload.setCountry(request.getCountry());
        payload.setReason(request.getReason());
        payload.setExperienceYears(request.getExperienceYears());
        payload.setPlannedPropertyCount(request.getPlannedPropertyCount());
        payload.setAcceptedTerms(request.isAcceptedTerms());
        payload.setAcceptedFraudPolicy(request.isAcceptedFraudPolicy());

        ApprovalRequest saved = buildAndSave(RequestType.MANAGER_ROLE_REQUEST, applicant, payload);

        log.info("Manager role request [{}] created for user [{}]", saved.getId(), applicant.getEmail());

        userActivityLogService.log(
                applicant,
                ActivityType.MANAGER_ROLE,
                "User applied for HOTEL_MANAGER role | Reason: " + request.getReason() +
                        " | Experience: " + request.getExperienceYears() + " years" +
                        " | Planned Properties: " + request.getPlannedPropertyCount() +
                        " | Location: " + request.getCity() + ", " + request.getState() + ", " + request.getCountry()
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public ApprovalRequestDto requestCustomStrategy(CustomStrategyRequest request) {
        User manager = getCurrentUser();
        log.info("User [{}] requesting custom pricing strategy", manager.getEmail());

        // ── Guard: must be a manager ──────────────────────────────
        if (!manager.getRoles().contains(Role.HOTEL_MANAGER)) {
            throw new UnAuthorisedException("Only Hotel Managers can request custom pricing strategies");
        }

        // ── Guard: duplicate pending request ──────────────────────
        if (approvalRepo.existsByRequestedByAndRequestTypeAndStatus(
                manager, RequestType.CUSTOM_STRATEGY_REQUEST, ApprovalStatus.PENDING)) {
            throw new BadRequestException(
                    "You already have a pending Strategy request. " +
                            "Wait for the current one to be reviewed before submitting another.");
        }

        // ── Validate cross-field rules ─────────────────────────────
        if (request.getMinPriceLimit() >= request.getMaxPriceLimit()) {
            throw new BadRequestException("minPriceLimit must be less than maxPriceLimit");
        }
        if ("CUSTOM".equalsIgnoreCase(request.getTriggerCondition())
                && (request.getCustomTriggerDescription() == null
                || request.getCustomTriggerDescription().isBlank())) {
            throw new BadRequestException(
                    "customTriggerDescription is required when triggerCondition is CUSTOM");
        }
        if (!"GLOBAL".equalsIgnoreCase(request.getScope()) && request.getScopeRefId() == null) {
            throw new BadRequestException("scopeRefId is required for scope: " + request.getScope());
        }

        // ── Build payload ─────────────────────────────────────────
        CustomStrategyPayload payload = new CustomStrategyPayload();
        payload.setStrategyName(request.getStrategyName());
        payload.setDescription(request.getDescription());
        payload.setUseCaseType(request.getUseCaseType());
        payload.setMultiplicationFactor(request.getMultiplicationFactor());
        payload.setMinPriceLimit(request.getMinPriceLimit());
        payload.setMaxPriceLimit(request.getMaxPriceLimit());
        payload.setScope(request.getScope());
        payload.setScopeRefId(request.getScopeRefId());
        payload.setTriggerCondition(request.getTriggerCondition());
        payload.setCustomTriggerDescription(request.getCustomTriggerDescription());
        payload.setJustification(request.getJustification());

        ApprovalRequest saved = buildAndSave(RequestType.CUSTOM_STRATEGY_REQUEST, manager, payload);

        log.info("Strategy request [{}] created by manager [{}]", saved.getId(), manager.getEmail());

        userActivityLogService.log(
                manager,
                ActivityType.CUSTOM_STRATEGY,
                "Custom Strategy Request | Name: " + request.getStrategyName() +
                        " | Justification: " + request.getJustification()
        );
        return toDto(saved);
    }

    @Override
    public List<ApprovalRequestDto> getMyRequests() {
        User current = getCurrentUser();
        return approvalRepo
                .findByRequestedByOrderBySubmittedAtDesc(current)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════════════════
    // SUPERADMIN ACTIONS
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public List<ApprovalRequestDto> getAllPendingRequests() {
        log.info("SuperAdmin fetching ALL pending approval requests");
        return approvalRepo
                .findByStatusOrderBySubmittedAtAsc(ApprovalStatus.PENDING)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApprovalRequestDto> getPendingByType(RequestType type) {
        log.info("SuperAdmin fetching pending [{}] requests", type);
        return approvalRepo
                .findByRequestTypeAndStatusOrderBySubmittedAtAsc(type, ApprovalStatus.PENDING)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ApprovalRequestDto approve(Long requestId) {
        log.info("SuperAdmin approving request ID: {}", requestId);

        ApprovalRequest req = findById(requestId);
        assertPending(req);

        // ── Stamp the review ──────────────────────────────────────
        req.setStatus(ApprovalStatus.APPROVED);
        req.setReviewedAt(LocalDateTime.now());
        req.setReviewedBy(getCurrentUser());

        // ── Type-specific side effects ────────────────────────────
        switch (req.getRequestType()) {
            case MANAGER_ROLE_REQUEST  -> approveManagerRole(req);
            case CUSTOM_STRATEGY_REQUEST -> approveCustomStrategy(req);
            case HOTEL_ACTIVATION      -> approveHotelActivation(req);
        }

        approvalRepo.save(req);
        log.info("Request [{}] of type [{}] APPROVED", requestId, req.getRequestType());

        User superAdmin = getCurrentUser();
        User requester = req.getRequestedBy();

        userActivityLogService.log(
                superAdmin,
                ActivityType.APPROVAL_APPROVED,
                "Approval APPROVED | RequestId: " + req.getId() +
                        " | Type: " + req.getRequestType() +
                        " | Requested By: " + requester.getName() +
                        " (" + requester.getEmail() + ")" +
                        " | Requested At: " + req.getSubmittedAt() +
                        " | Reviewed By: " + superAdmin.getName() +
                        " (" + superAdmin.getEmail() + ")"
        );
        return toDto(req);
    }

    @Override
    @Transactional
    public ApprovalRequestDto reject(Long requestId, String reason) {
        log.info("SuperAdmin rejecting request ID: {}", requestId);

        ApprovalRequest req = findById(requestId);
        assertPending(req);

        req.setStatus(ApprovalStatus.REJECTED);
        req.setRejectionReason(reason);
        req.setReviewedAt(LocalDateTime.now());
        req.setReviewedBy(getCurrentUser());

        // ── Type-specific side effects on rejection ───────────────
        if (req.getRequestType() == RequestType.HOTEL_ACTIVATION) {
            // Revert hotel back to REJECTED so manager knows to fix it
            HotelActivationPayload p = deserialize(req.getPayloadJson(), HotelActivationPayload.class);
            Hotel hotel = findHotelById(p.getHotelId());
            hotel.setStatus(HotelStatus.REJECTED);
            hotelRepository.save(hotel);
        }

        approvalRepo.save(req);
        log.info("Request [{}] REJECTED — reason: {}", requestId, reason);
        User superAdmin = getCurrentUser();
        User requester = req.getRequestedBy();

        userActivityLogService.log(
                superAdmin,
                ActivityType.APPROVAL_REJECTED,
                "Approval REJECTED | RequestId: " + req.getId() +
                        " | Type: " + req.getRequestType() +
                        " | Requested By: " + requester.getName() +
                        " (" + requester.getEmail() + ")" +
                        " | Requested At: " + req.getSubmittedAt() +
                        " | Rejection Reason: " + reason +
                        " | Reviewed By: " + superAdmin.getName() +
                        " (" + superAdmin.getEmail() + ")"
        );
        return toDto(req);
    }

    // ══════════════════════════════════════════════════════════════════════
    // PRIVATE — Approval side effects
    // ══════════════════════════════════════════════════════════════════════

    /** Grant HOTEL_MANAGER role to the applicant */
    private void approveManagerRole(ApprovalRequest req) {
        User applicant = req.getRequestedBy();
        applicant.getRoles().add(Role.HOTEL_MANAGER);
        userRepository.save(applicant);
        log.info("User [{}] promoted to HOTEL_MANAGER", applicant.getEmail());
    }

    /** Deserialize payload and delegate to HotelPricingStrategyService.createCustomStrategy() */
    private void approveCustomStrategy(ApprovalRequest req) {
        CustomStrategyPayload payload =
                deserialize(req.getPayloadJson(), CustomStrategyPayload.class);

        // Map approval payload → the DTO that createCustomStrategy() already expects.
        // BigDecimal.valueOf preserves precision; strategyName is uppercased by the service.
        CustomStrategyRequestDto dto = new CustomStrategyRequestDto();
        dto.setStrategyName(payload.getStrategyName());
        dto.setMultiplicationFactor(
                java.math.BigDecimal.valueOf(payload.getMultiplicationFactor()));

        pricingStrategyService.createCustomStrategy(dto, req.getRequestedBy());

        log.info("Custom strategy [{}] created and activated for user [{}]",
                payload.getStrategyName(), req.getRequestedBy().getEmail());
    }

    /** Activate hotel + initialise room inventory — same logic as before */
    private void approveHotelActivation(ApprovalRequest req) {
        HotelActivationPayload payload =
                deserialize(req.getPayloadJson(), HotelActivationPayload.class);

        Hotel hotel = hotelRepository.findById(payload.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hotel not found with ID: " + payload.getHotelId()));

        // Activate hotel
        hotel.setStatus(HotelStatus.ACTIVE);

        // Initialise inventory for every room (same as old SuperUserServiceImpl)
        for (Room room : hotel.getRooms()) {
            inventoryService.initializedRoomForAYear(room);
        }

        hotelRepository.save(hotel);
        log.info("Hotel [{}] approved and now ACTIVE", hotel.getId());
    }

    // ══════════════════════════════════════════════════════════════════════
    // PRIVATE — Helpers
    // ══════════════════════════════════════════════════════════════════════

    private ApprovalRequest buildAndSave(RequestType type, User applicant, Object payload) {
        ApprovalRequest req = ApprovalRequest.builder()
                .requestType(type)
                .requestedBy(applicant)
                .status(ApprovalStatus.PENDING)
                .payloadJson(serialize(payload))
                .build();
        return approvalRepo.save(req);
    }

    private ApprovalRequest findById(Long id) {
        return approvalRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Approval request not found with ID: " + id));
    }

    private Hotel findHotelById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hotel not found with ID: " + id));
    }

    private void assertPending(ApprovalRequest req) {
        if (!ApprovalStatus.PENDING.equals(req.getStatus())) {
            throw new BadRequestException(
                    "Request [" + req.getId() + "] is already " + req.getStatus() +
                            " — only PENDING requests can be acted upon");
        }
    }

    // ── JSON helpers ───────────────────────────────────────────────
    private String serialize(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize approval payload", e);
        }
    }

    private <T> T deserialize(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize approval payload", e);
        }
    }

    // ── DTO mapper ─────────────────────────────────────────────────
    private ApprovalRequestDto toDto(ApprovalRequest req) {
        ApprovalRequestDto dto = new ApprovalRequestDto();
        dto.setId(req.getId());
        dto.setRequestType(req.getRequestType());
        dto.setStatus(req.getStatus());
        dto.setSubmittedAt(req.getSubmittedAt());
        dto.setRejectionReason(req.getRejectionReason());
        dto.setReviewedAt(req.getReviewedAt());

        // submitter
        User submitter = req.getRequestedBy();
        dto.setRequestedById(submitter.getId());
        dto.setRequestedByName(submitter.getName());
        dto.setRequestedByEmail(submitter.getEmail());

        // reviewer (nullable)
        if (req.getReviewedBy() != null) {
            dto.setReviewedByEmail(req.getReviewedBy().getEmail());
        }

        // payload — enriched per type
        dto.setPayload(buildEnrichedPayload(req));

        return dto;
    }

    /**
     * Deserializes payloadJson into the correct typed payload.
     *
     * For HOTEL_ACTIVATION: enriches with full hotel + rooms data so
     * SuperAdmin sees everything in one response — same data that
     * HotelApprovalRequestDto.hotel and .rooms used to carry.
     *
     * For MANAGER_ROLE_REQUEST and CUSTOM_STRATEGY: raw payload already
     * contains all necessary fields, returned as-is.
     */
    private Object buildEnrichedPayload(ApprovalRequest req) {
        return switch (req.getRequestType()) {

            case HOTEL_ACTIVATION -> {
                HotelActivationPayload base =
                        deserialize(req.getPayloadJson(), HotelActivationPayload.class);

                Hotel hotel = hotelRepository.findById(base.getHotelId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Hotel not found with ID: " + base.getHotelId()));

                // Build enriched wrapper — mirrors old HotelApprovalRequestDto structure
                EnrichedHotelActivationPayload enriched = new EnrichedHotelActivationPayload();
                enriched.setHotelId(base.getHotelId());
                enriched.setHotel(modelMapper.map(hotel, HotelDto.class));
                enriched.setRooms(hotel.getRooms()
                        .stream()
                        .map(r -> modelMapper.map(r, RoomDto.class))
                        .collect(Collectors.toList()));
                yield enriched;
            }

            case MANAGER_ROLE_REQUEST ->
                    deserialize(req.getPayloadJson(), ManagerRolePayload.class);

            case CUSTOM_STRATEGY_REQUEST ->
                    deserialize(req.getPayloadJson(), CustomStrategyPayload.class);
        };
    }
}