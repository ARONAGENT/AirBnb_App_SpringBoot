package com.majorproject.airbnbApp.dtos.hotel;

import com.majorproject.airbnbApp.entities.HotelContactInfo;
import com.majorproject.airbnbApp.entities.enums.HotelStatus;
import jakarta.validation.constraints.AssertFalse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class HotelDto implements Serializable {
    private Long id;

    @NotNull(message = "name field cannot be null")
    @NotBlank(message = "Name should not be Empty ")
    private String name;

    @NotBlank(message = "city should not be Empty ")
    @NotNull(message = "city field cannot be null")
    private String city;

    private String[] photos;
    private String[] amenities;
    private HotelContactInfo contactInfo;

    // policy is optional at creation — manager fills it before submitting for approval
    private HotelPolicyDto policy;

    // read-only — always set by server, never by client
    private HotelStatus status;
}
