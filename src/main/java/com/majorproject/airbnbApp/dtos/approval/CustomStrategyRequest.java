package com.majorproject.airbnbApp.dtos.approval;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Incoming request body for POST /approvals/strategy
 * Sent by a HOTEL_MANAGER who wants a custom pricing strategy approved.
 */
@Data
public class CustomStrategyRequest {

    @NotBlank(message = "Strategy name is required")
    private String strategyName;

    @NotBlank(message = "Description is required")
    @Size(min = 10, message = "Description must be at least 10 characters")
    private String description;

    /** SURGE | DISCOUNT | FESTIVAL | SEASONAL */
    @NotBlank(message = "Use case type is required")
    private String useCaseType;

    // ── Pricing params ─────────────────────────────────────────────
    @NotNull(message = "Multiplication factor is required")
    @DecimalMin(value = "0.1", message = "Factor must be at least 0.1")
    @DecimalMax(value = "5.0", message = "Factor cannot exceed 5.0 (500%)")
    private Double multiplicationFactor;

    @NotNull(message = "Minimum price limit is required")
    @Positive(message = "Min price must be positive")
    private Double minPriceLimit;

    @NotNull(message = "Maximum price limit is required")
    @Positive(message = "Max price must be positive")
    private Double maxPriceLimit;

    // ── Scope ──────────────────────────────────────────────────────
    /** HOTEL | CITY | ROOM_TYPE | GLOBAL */
    @NotBlank(message = "Scope is required")
    private String scope;

    /** Required unless scope = GLOBAL */
    private Long scopeRefId;

    // ── Trigger ────────────────────────────────────────────────────
    /** WEEKEND | FESTIVAL | HIGH_DEMAND | LOW_DEMAND | CUSTOM */
    @NotBlank(message = "Trigger condition is required")
    private String triggerCondition;

    /** Required when triggerCondition = CUSTOM */
    private String customTriggerDescription;

    // ── Justification ──────────────────────────────────────────────
    @NotBlank(message = "Business justification is required")
    @Size(min = 20, message = "Justification must be at least 20 characters")
    private String justification;
}