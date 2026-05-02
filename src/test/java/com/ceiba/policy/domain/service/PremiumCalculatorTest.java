package com.ceiba.policy.domain.service;

import com.ceiba.policy.domain.exception.BusinessException;
import com.ceiba.policy.domain.model.CoverageType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PremiumCalculatorTest {

    private final PremiumCalculator calculator = new PremiumCalculator();

    @Test
    void shouldCalculatePremiumForVidaPremiumAge40() {
        BigDecimal premium = calculator.calculate(BigDecimal.valueOf(200_000_000), CoverageType.VIDA_PREMIUM, 40);
        assertEquals(new BigDecimal("173333.33"), premium);
    }

    @Test
    void shouldFailForAgeGreaterThan70() {
        assertThrows(BusinessException.class,
                () -> calculator.calculate(BigDecimal.valueOf(100_000_000), CoverageType.SALUD, 71));
    }
}

