package com.zq.asset.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DepreciationCalculator {

    private DepreciationCalculator() {
    }

    public static BigDecimal calculateCurrentValue(BigDecimal purchasePrice, LocalDate purchaseDate, int depreciationYears) {
        return calculateCurrentValue(purchasePrice, purchaseDate, depreciationYears, LocalDate.now());
    }

    public static BigDecimal calculateCurrentValue(BigDecimal purchasePrice, LocalDate purchaseDate, int depreciationYears, LocalDate currentDate) {
        if (purchasePrice == null || purchaseDate == null) {
            return BigDecimal.ZERO;
        }

        if (depreciationYears <= 0) {
            return purchasePrice;
        }

        if (currentDate.isBefore(purchaseDate)) {
            return purchasePrice;
        }

        long monthsUsed = ChronoUnit.MONTHS.between(purchaseDate, currentDate);
        int totalMonths = depreciationYears * 12;

        if (monthsUsed >= totalMonths) {
            return BigDecimal.ZERO;
        }

        BigDecimal remainingMonths = BigDecimal.valueOf(totalMonths - monthsUsed);
        BigDecimal totalMonthsDecimal = BigDecimal.valueOf(totalMonths);
        BigDecimal depreciationRate = remainingMonths.divide(totalMonthsDecimal, 6, RoundingMode.HALF_UP);

        return purchasePrice.multiply(depreciationRate).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateMonthlyDepreciation(BigDecimal purchasePrice, int depreciationYears) {
        if (purchasePrice == null || depreciationYears <= 0) {
            return BigDecimal.ZERO;
        }
        int totalMonths = depreciationYears * 12;
        return purchasePrice.divide(BigDecimal.valueOf(totalMonths), 6, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateAccumulatedDepreciation(BigDecimal purchasePrice, LocalDate purchaseDate, int depreciationYears) {
        return calculateAccumulatedDepreciation(purchasePrice, purchaseDate, depreciationYears, LocalDate.now());
    }

    public static BigDecimal calculateAccumulatedDepreciation(BigDecimal purchasePrice, LocalDate purchaseDate, int depreciationYears, LocalDate currentDate) {
        if (purchasePrice == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal currentValue = calculateCurrentValue(purchasePrice, purchaseDate, depreciationYears, currentDate);
        return purchasePrice.subtract(currentValue).setScale(2, RoundingMode.HALF_UP);
    }
}
