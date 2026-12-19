package com.civicpulse.reporting;
import com.civicpulse.reporting.service.KpiCalculator;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
class KpiCalculatorTest {
    @Test void percentageIsRoundedToOneDecimal(){
        assertEquals(new BigDecimal("94.0"),KpiCalculator.percent(47,50));
        assertEquals(new BigDecimal("66.7"),KpiCalculator.percent(2,3));
    }
    @Test void zeroTotalReturnsZero(){assertEquals(BigDecimal.ZERO,KpiCalculator.percent(0,0));}
    @Test void averageHoursIsCorrect(){assertEquals(new BigDecimal("47.0"),KpiCalculator.average(94,2));}
}
