package com.majorproject.airbnbApp.controllers;

import com.majorproject.airbnbApp.dtos.approval.ApprovalRequestDto;
import com.majorproject.airbnbApp.dtos.approval.CustomStrategyRequest;
import com.majorproject.airbnbApp.dtos.approval.ManagerRoleRequest;
import com.majorproject.airbnbApp.services.ApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints available to any authenticated user or HOTEL_MANAGER.
 *
 * Base path: /approvals
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │  POST   /approvals/manager-role    → apply to become a manager  │
 * │  POST   /approvals/strategy        → request custom strategy     │
 * │  GET    /approvals/my              → view own request history    │
 * └──────────────────────────────────────────────────────────────────┘
 */
@RestController
@RequestMapping("/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    /**
     * Any authenticated user can apply to become a Hotel Manager.
     * A PENDING ApprovalRequest is created; SuperAdmin reviews it.
     *
     * Returns 201 CREATED with the new ApprovalRequestDto.
     */
    @PostMapping("/manager-role")
    public ResponseEntity<ApprovalRequestDto> applyForManagerRole(
            @Valid @RequestBody ManagerRoleRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(approvalService.applyForManagerRole(request));
    }

    /**
     * An existing HOTEL_MANAGER can request a custom pricing strategy.
     * A PENDING ApprovalRequest is created; SuperAdmin reviews it.
     *
     * Returns 201 CREATED with the new ApprovalRequestDto.
     */
    @PostMapping("/strategy")
    public ResponseEntity<ApprovalRequestDto> requestCustomStrategy(
            @Valid @RequestBody CustomStrategyRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(approvalService.requestCustomStrategy(request));
    }

    /**
     * Returns all approval requests submitted by the currently
     * authenticated user, newest first.
     */
    @GetMapping("/my")
    public ResponseEntity<List<ApprovalRequestDto>> getMyRequests() {
        return ResponseEntity.ok(approvalService.getMyRequests());
    }
}