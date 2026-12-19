package com.civicpulse.reporting.dto;
import java.time.LocalDate;
public record DailyPoint(LocalDate day,long filed,long resolved) {}
