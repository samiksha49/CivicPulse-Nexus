package com.civicpulse.welfare.dto;

import java.util.List;

public record EligibilityResult(boolean eligible, List<String> reasons) {}
