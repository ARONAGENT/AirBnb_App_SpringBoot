package com.majorproject.airbnbApp.entities.enums;

public enum CancellationPolicy {
    FREE_CANCELLATION,        // cancel anytime, full refund
    FREE_BEFORE_24_HOURS,     // free if cancelled 24 h before check-in
    FREE_BEFORE_48_HOURS,     // free if cancelled 48 h before check-in
    FREE_BEFORE_7_DAYS,       // free if cancelled 7 days before check-in
    NON_REFUNDABLE
}
