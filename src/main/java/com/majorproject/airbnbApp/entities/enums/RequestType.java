package com.majorproject.airbnbApp.entities.enums;

/**
 * Discriminator for the generic ApprovalRequest table.
 * Each value maps to a different payload shape stored in payloadJson.
 */
public enum RequestType {
    HOTEL_ACTIVATION,
    MANAGER_ROLE_REQUEST,
    CUSTOM_STRATEGY_REQUEST
}
