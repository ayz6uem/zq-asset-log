package com.zq.asset.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("折旧计算器测试")
class DepreciationCalculatorTest {

    @Test
    @DisplayName("测试直线法折旧计算 - 刚购入")
    void testCalculateCurrentValue_JustPurchased() {
        BigDecimal purchasePrice = new BigDecimal("10000.00");
        LocalDate purchaseDate = LocalDate.now();
        int depreciationYears = 5;

        BigDecimal currentValue = DepreciationCalculator.calculateCurrentValue(
                purchasePrice, purchaseDate, depreciationYears);

        assertEquals(purchasePrice.setScale(2, RoundingMode.HALF_UP), currentValue);
    }

    @Test
    @DisplayName("测试直线法折旧计算 - 使用半年后")
    void testCalculateCurrentValue_AfterSixMonths() {
        BigDecimal purchasePrice = new BigDecimal("10000.00");
        LocalDate purchaseDate = LocalDate.now().minusMonths(6);
        int depreciationYears = 5;

        BigDecimal currentValue = DepreciationCalculator.calculateCurrentValue(
                purchasePrice, purchaseDate, depreciationYears);

        BigDecimal expected = purchasePrice.multiply(new BigDecimal("54"))
                .divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP);
        assertEquals(expected, currentValue);
    }

    @Test
    @DisplayName("测试直线法折旧计算 - 使用满5年")
    void testCalculateCurrentValue_AfterFiveYears() {
        BigDecimal purchasePrice = new BigDecimal("10000.00");
        LocalDate purchaseDate = LocalDate.now().minusYears(5);
        int depreciationYears = 5;

        BigDecimal currentValue = DepreciationCalculator.calculateCurrentValue(
                purchasePrice, purchaseDate, depreciationYears);

        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), currentValue);
    }

    @Test
    @DisplayName("测试直线法折旧计算 - 超过折旧年限")
    void testCalculateCurrentValue_OverDepreciationYears() {
        BigDecimal purchasePrice = new BigDecimal("10000.00");
        LocalDate purchaseDate = LocalDate.now().minusYears(6);
        int depreciationYears = 5;

        BigDecimal currentValue = DepreciationCalculator.calculateCurrentValue(
                purchasePrice, purchaseDate, depreciationYears);

        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), currentValue);
    }

    @Test
    @DisplayName("测试折旧计算 - 购买日期在当前日期之后")
    void testCalculateCurrentValue_PurchaseDateAfterCurrent() {
        BigDecimal purchasePrice = new BigDecimal("10000.00");
        LocalDate purchaseDate = LocalDate.now().plusMonths(1);
        int depreciationYears = 5;

        BigDecimal currentValue = DepreciationCalculator.calculateCurrentValue(
                purchasePrice, purchaseDate, depreciationYears);

        assertEquals(purchasePrice.setScale(2, RoundingMode.HALF_UP), currentValue);
    }

    @Test
    @DisplayName("测试折旧计算 - 折旧年限为0或负数")
    void testCalculateCurrentValue_InvalidDepreciationYears() {
        BigDecimal purchasePrice = new BigDecimal("10000.00");
        LocalDate purchaseDate = LocalDate.now().minusYears(2);

        BigDecimal currentValue1 = DepreciationCalculator.calculateCurrentValue(
                purchasePrice, purchaseDate, 0);
        assertEquals(purchasePrice.setScale(2, RoundingMode.HALF_UP), currentValue1);

        BigDecimal currentValue2 = DepreciationCalculator.calculateCurrentValue(
                purchasePrice, purchaseDate, -1);
        assertEquals(purchasePrice.setScale(2, RoundingMode.HALF_UP), currentValue2);
    }

    @Test
    @DisplayName("测试月折旧额计算")
    void testCalculateMonthlyDepreciation() {
        BigDecimal purchasePrice = new BigDecimal("6000.00");
        int depreciationYears = 5;

        BigDecimal monthly = DepreciationCalculator.calculateMonthlyDepreciation(
                purchasePrice, depreciationYears);

        BigDecimal expected = purchasePrice.divide(
                new BigDecimal(depreciationYears * 12), 6, RoundingMode.HALF_UP);
        assertEquals(expected, monthly);
    }

    @Test
    @DisplayName("测试累计折旧计算")
    void testCalculateAccumulatedDepreciation() {
        BigDecimal purchasePrice = new BigDecimal("12000.00");
        LocalDate purchaseDate = LocalDate.now().minusYears(1);
        int depreciationYears = 5;

        BigDecimal accumulated = DepreciationCalculator.calculateAccumulatedDepreciation(
                purchasePrice, purchaseDate, depreciationYears);

        BigDecimal currentValue = DepreciationCalculator.calculateCurrentValue(
                purchasePrice, purchaseDate, depreciationYears);
        assertEquals(purchasePrice.subtract(currentValue).setScale(2, RoundingMode.HALF_UP), accumulated);
    }

    @Test
    @DisplayName("测试空值处理")
    void testCalculateCurrentValue_NullValues() {
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                DepreciationCalculator.calculateCurrentValue(null, LocalDate.now(), 5));
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                DepreciationCalculator.calculateCurrentValue(new BigDecimal("10000"), null, 5));
    }
}
