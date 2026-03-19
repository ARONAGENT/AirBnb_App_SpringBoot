package com.majorproject.airbnbApp.dtos.approval;

import lombok.Data;

/**
 * Payload stored in payloadJson for MANAGER_ROLE_REQUEST.
 *
 * Security note:
 *   - Never store the full Aadhaar/PAN number.
 *   - documentLastFour holds only the last 4 digits  (e.g. "1234").
 *   - documentImageUrl points to a secure cloud-storage object (S3 / Cloudinary).
 */
@Data
public class ManagerRolePayload {

    // ── Identity verification ──────────────────────────────────────
    /** AADHAAR | PAN | DRIVING_LICENSE */
    private String documentType;

    /** Last 4 digits only — e.g. "1234". Full number is NEVER stored. */
    private String documentLastFour;

    /**
     * Secure URL to the uploaded document image/PDF.
     * Frontend must upload to cloud storage first and pass the resulting URL here.
     */
    private String documentImageUrl;

    // ── Personal details ───────────────────────────────────────────
    /** MALE | FEMALE | OTHER */
    private String gender;

    /** ISO date string, e.g. "1995-06-15" */
    private String dateOfBirth;

    private String city;
    private String state;
    private String country;

    // ── Professional intent ────────────────────────────────────────
    /** Free-text: "Why do you want to become a manager?" */
    private String reason;

    /** Years of hospitality experience. 0 = no experience (optional). */
    private Integer experienceYears;

    /** How many properties does the applicant plan to manage? */
    private Integer plannedPropertyCount;

    // ── Agreement flags (must both be true to pass validation) ────
    private boolean acceptedTerms;
    private boolean acceptedFraudPolicy;
}