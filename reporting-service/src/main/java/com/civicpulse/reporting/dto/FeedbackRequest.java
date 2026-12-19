package com.civicpulse.reporting.dto;
import jakarta.validation.constraints.*;

public record FeedbackRequest(@NotNull(message="citizenId is required") Long citizenId,
 @Min(value=1,message="Rating must be 1 to 5") @Max(value=5,message="Rating must be 1 to 5") int rating,
 @Size(max=250,message="Remarks: 250 characters maximum") String remarks) {}
