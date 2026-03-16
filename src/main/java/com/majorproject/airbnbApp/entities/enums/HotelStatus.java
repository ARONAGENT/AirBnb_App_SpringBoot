package com.majorproject.airbnbApp.entities.enums;

    public enum HotelStatus {
        DRAFT,             // just created, not yet submitted
        PENDING_APPROVAL,  // manager submitted, waiting for superuser
        ACTIVE,            // approved & live
        REJECTED,          // rejected by superuser
        INACTIVE           // manually deactivated after being live
    }

