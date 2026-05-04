package com.zq.asset.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("资产编码生成器测试")
class AssetCodeGeneratorTest {

    @Test
    @DisplayName("测试资产编码生成规则 - {类别代码}-{购入年份}-{6位序号}")
    void testGenerate() {
        String categoryCode = "COMP";
        int sequence = 1;

        String assetCode = AssetCodeGenerator.generate(categoryCode, sequence);

        String expectedYear = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        assertEquals(categoryCode + "-" + expectedYear + "-000001", assetCode);
    }

    @Test
    @DisplayName("测试资产编码生成 - 指定年份")
    void testGenerateWithYear() {
        String categoryCode = "LAPTOP";
        int year = 2023;
        int sequence = 123;

        String assetCode = AssetCodeGenerator.generate(categoryCode, year, sequence);

        assertEquals("LAPTOP-2023-000123", assetCode);
    }

    @Test
    @DisplayName("测试资产编码生成 - 从购入日期生成")
    void testGenerateFromDate() {
        String categoryCode = "PRINTER";
        LocalDate purchaseDate = LocalDate.of(2024, 5, 15);
        int sequence = 9999;

        String assetCode = AssetCodeGenerator.generateFromDate(categoryCode, purchaseDate, sequence);

        assertEquals("PRINTER-2024-009999", assetCode);
    }

    @Test
    @DisplayName("测试序号补零 - 6位格式")
    void testSequencePadding() {
        String categoryCode = "COMP";

        assertEquals("COMP-2023-000001", AssetCodeGenerator.generate(categoryCode, 2023, 1));
        assertEquals("COMP-2023-000010", AssetCodeGenerator.generate(categoryCode, 2023, 10));
        assertEquals("COMP-2023-000100", AssetCodeGenerator.generate(categoryCode, 2023, 100));
        assertEquals("COMP-2023-001000", AssetCodeGenerator.generate(categoryCode, 2023, 1000));
        assertEquals("COMP-2023-010000", AssetCodeGenerator.generate(categoryCode, 2023, 10000));
        assertEquals("COMP-2023-100000", AssetCodeGenerator.generate(categoryCode, 2023, 100000));
        assertEquals("COMP-2023-999999", AssetCodeGenerator.generate(categoryCode, 2023, 999999));
    }

    @Test
    @DisplayName("测试不同类别代码")
    void testDifferentCategoryCodes() {
        assertEquals("DESK-2024-000001", AssetCodeGenerator.generate("DESK", 2024, 1));
        assertEquals("MONITOR-2024-000001", AssetCodeGenerator.generate("MONITOR", 2024, 1));
        assertEquals("NETWORK-2024-000001", AssetCodeGenerator.generate("NETWORK", 2024, 1));
        assertEquals("SOFT-2024-000001", AssetCodeGenerator.generate("SOFT", 2024, 1));
    }
}
