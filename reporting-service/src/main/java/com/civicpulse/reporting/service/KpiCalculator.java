package com.civicpulse.reporting.service;
import java.math.*;
public final class KpiCalculator {
    private KpiCalculator() {}
    public static BigDecimal percent(long part,long total) {
        if(total==0)return BigDecimal.ZERO;
        return BigDecimal.valueOf(part).multiply(BigDecimal.valueOf(100))
          .divide(BigDecimal.valueOf(total),1,RoundingMode.HALF_UP);
    }
    public static BigDecimal average(long sum,long count) {
        if(count==0)return BigDecimal.ZERO;
        return BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(count),1,RoundingMode.HALF_UP);
    }
}
