package com.civicpulse.welfare.dto;

import java.time.LocalDate;

// Matches CitizenResponse from Milestone 1 (wardNumber, not ward).
public record CitizenDto(Long id, String fullName, LocalDate dateOfBirth, Integer wardNumber) {}
