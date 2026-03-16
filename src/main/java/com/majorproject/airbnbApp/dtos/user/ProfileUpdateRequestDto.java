package com.majorproject.airbnbApp.dtos.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.majorproject.airbnbApp.entities.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class ProfileUpdateRequestDto implements Serializable {

    @NotNull(message = "name is required")
    @NotBlank(message = "name cannot be blank")
    private String name;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;
    private Gender gender;
}
