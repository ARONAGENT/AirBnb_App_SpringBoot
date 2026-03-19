package com.majorproject.airbnbApp.dtos.approval;

import jakarta.validation.constraints.*;
import lombok.Data;

// ─────────────────────────────────────────────────────────────────────────────
// 1.  Manager Role Application  (POST /approvals/manager-role)
// ─────────────────────────────────────────────────────────────────────────────
@Data
public class ManagerRoleRequest {

    @NotBlank(message = "Document type is required")
    private String documentType;           // AADHAAR | PAN | DRIVING_LICENSE

    @NotBlank(message = "Document last four digits are required")
    @Size(min = 4, max = 4, message = "Provide exactly the last 4 digits")
    @Pattern(regexp = "\\d{4}", message = "Must be 4 numeric digits")
    private String documentLastFour;

    @NotBlank(message = "Document image URL is required")
    private String documentImageUrl;       // pre-uploaded to cloud storage

    @NotBlank(message = "Gender is required")
    private String gender;

    @NotBlank(message = "Date of birth is required")
    private String dateOfBirth;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Country is required")
    private String country;

    @NotBlank(message = "Please tell us why you want to become a manager")
    @Size(min = 20, message = "Reason must be at least 20 characters")
    private String reason;

    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experienceYears;

    @Min(value = 1, message = "You must plan to manage at least one property")
    private Integer plannedPropertyCount;

    @AssertTrue(message = "You must accept the platform terms")
    private boolean acceptedTerms;

    @AssertTrue(message = "You must accept the fraud policy")
    private boolean acceptedFraudPolicy;
}