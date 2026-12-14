package com.civicpulse.welfare.dto;

import java.util.List;

public record ComplianceResult(boolean compliant, List<String> violations) {}
