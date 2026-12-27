package com.goldloan.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MtmService {

    public record MtmEvaluation(
        BigDecimal collateralValue,
        BigDecimal currentLtv,
        BigDecimal shortfallAmount,
        boolean breach
    ) {}

    public MtmEvaluation evaluate(
            BigDecimal netWeightGrams,
            BigDecimal newRatePerGram,
            BigDecimal principalAmount,
            BigDecimal ltvCap
    ) {
        BigDecimal collateralValue = netWeightGrams
                .multiply(newRatePerGram)
                .setScale(2, RoundingMode.HALF_UP);

        if (collateralValue.compareTo(BigDecimal.ZERO) <= 0) {
            return new MtmEvaluation(collateralValue, BigDecimal.ONE, principalAmount, true);
        }

        BigDecimal currentLtv = principalAmount
                .divide(collateralValue, 4, RoundingMode.HALF_UP);

        BigDecimal maxAllowedPrincipal = collateralValue
                .multiply(ltvCap)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal shortfall = principalAmount.subtract(maxAllowedPrincipal);
        if (shortfall.compareTo(BigDecimal.ZERO) < 0) {
            shortfall = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        boolean breach = currentLtv.compareTo(ltvCap) > 0;
        return new MtmEvaluation(collateralValue, currentLtv, shortfall, breach);
    }
}
