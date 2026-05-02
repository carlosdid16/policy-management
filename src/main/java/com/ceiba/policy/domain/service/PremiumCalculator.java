package com.ceiba.policy.domain.service;

import com.ceiba.policy.domain.exception.BusinessException;
import com.ceiba.policy.domain.model.CoverageType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PremiumCalculator {

    public BigDecimal calculate(BigDecimal sumInsured, CoverageType coverageType, int age) {
        BigDecimal coverageFactor = coverageFactor(coverageType);
        BigDecimal ageFactor = ageFactor(age);
        return sumInsured
                .multiply(coverageFactor)
                .multiply(ageFactor)
                .divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal coverageFactor(CoverageType coverageType) {
        return switch (coverageType) {
            case VIDA_BASICA -> BigDecimal.valueOf(0.005);
            case VIDA_PREMIUM -> BigDecimal.valueOf(0.008);
            case SALUD -> BigDecimal.valueOf(0.012);
        };
    }

    private BigDecimal ageFactor(int age) {
        if (age >= 18 && age <= 30) {
            return BigDecimal.valueOf(1.0);
        }
        if (age <= 45) {
            return BigDecimal.valueOf(1.3);
        }
        if (age <= 60) {
            return BigDecimal.valueOf(1.7);
        }
        if (age <= 70) {
            return BigDecimal.valueOf(2.2);
        }
        throw new BusinessException("Edad no asegurable para calculo de prima", HttpStatus.UNPROCESSABLE_ENTITY);
    }
}

