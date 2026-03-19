package com.majorproject.airbnbApp.dtos.approval;
import lombok.Data;

/**
 * Payload stored in payloadJson for CUSTOM_STRATEGY_REQUEST.
 *
 * Once approved by SuperAdmin, the service will use these fields
 * to create and activate the PricingStrategy entity.
 */
@Data
public class CustomStrategyPayload {

    // ── Strategy identity ──────────────────────────────────────────
    /** Human-readable name, e.g. "Weekend Surge Pricing" */
    private String strategyName;

    private String description;

    /** SURGE | DISCOUNT | FESTIVAL | SEASONAL */
    private String useCaseType;

    // ── Pricing parameters ─────────────────────────────────────────
    /**
     * Price multiplier applied to the base room price.
     * e.g. 1.5 = 50 % surge, 0.8 = 20 % discount.
     * Validation: must be between 0.1 and 5.0.
     */
    private Double multiplicationFactor;

    /** Floor price in ₹ — no room can be priced below this. */
    private Double minPriceLimit;

    /** Ceiling price in ₹ — SuperAdmin scrutinises this. */
    private Double maxPriceLimit;

    // ── Scope — where the strategy applies ────────────────────────
    /** HOTEL | CITY | ROOM_TYPE | GLOBAL */
    private String scope;

    /**
     * Reference ID for the scope.
     * e.g. hotelId if scope=HOTEL, roomTypeId if scope=ROOM_TYPE.
     * Null when scope=GLOBAL.
     */
    private Long scopeRefId;

    // ── Trigger condition ──────────────────────────────────────────
    /** WEEKEND | FESTIVAL | HIGH_DEMAND | LOW_DEMAND | CUSTOM */
    private String triggerCondition;

    /**
     * Required when triggerCondition=CUSTOM.
     * Describes the custom trigger in plain English.
     */
    private String customTriggerDescription;

    // ── Business justification ─────────────────────────────────────
    /** "Why do you need this strategy?" — SuperAdmin reads this. */
    private String justification;
}