package com.majorproject.airbnbApp.dtos.approval;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Request body for PATCH /approvals/{id}/reject
 * Used for ALL request types (hotel, manager, strategy).
 */
@Data
public class RejectApprovalRequest {

    @NotBlank(message = "Rejection reason is required")
    @Size(min = 10, message = "Please provide a meaningful reason (min 10 characters)")
    private String reason;
}