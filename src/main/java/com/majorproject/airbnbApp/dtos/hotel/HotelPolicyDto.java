package com.majorproject.airbnbApp.dtos.hotel;

import com.majorproject.airbnbApp.entities.HotelPolicy;
import com.majorproject.airbnbApp.entities.enums.CancellationPolicy;
import lombok.Data;

import java.time.LocalTime;

@Data
public class HotelPolicyDto {
    private LocalTime checkInTime;
    private LocalTime checkOutTime;

    private CancellationPolicy cancellationPolicy;

    private Boolean petsAllowed;
    private Boolean smokingAllowed;
    private Boolean partiesAllowed;

    private String additionalTerms;
}
