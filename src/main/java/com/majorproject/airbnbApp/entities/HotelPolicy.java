package com.majorproject.airbnbApp.entities;

import com.majorproject.airbnbApp.entities.enums.CancellationPolicy;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalTime;

@Embeddable
@Table(name = "hotel_policies")
@Data
public class HotelPolicy {


    // ── Check-in / Check-out ──────────────────────────────────────────────
    private LocalTime checkInTime;          // e.g. 14:00
    private LocalTime checkOutTime;         // e.g. 11:00

    // ── Cancellation ──────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    private CancellationPolicy cancellationPolicy;

    // ── House Rules ───────────────────────────────────────────────────────
    private Boolean petsAllowed;
    private Boolean smokingAllowed;
    private Boolean partiesAllowed;

    // ── Free-text T&C ─────────────────────────────────────────────────────
    @Column(length = 3000)
    private String additionalTerms; // free-text T&C
}