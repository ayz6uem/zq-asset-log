package com.zq.asset.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("申请单号生成器测试")
class RequestNoGeneratorTest {

    @Test
    @DisplayName("测试申请单号生成格式")
    void testGenerate() {
        String requestNo = RequestNoGenerator.generate();

        assertNotNull(requestNo);
        assertTrue(requestNo.startsWith("REQ-"));
        assertEquals(26, requestNo.length());
    }

    @Test
    @DisplayName("测试申请单号唯一性")
    void testGenerate_Unique() {
        String no1 = RequestNoGenerator.generate();
        String no2 = RequestNoGenerator.generate();

        assertNotEquals(no1, no2);
    }

    @Test
    @DisplayName("测试盘点单号生成格式")
    void testGenerateInventoryNo() {
        String inventoryNo = RequestNoGenerator.generateInventoryNo();

        assertNotNull(inventoryNo);
        assertTrue(inventoryNo.startsWith("INV-"));
        assertEquals(24, inventoryNo.length());
    }

    @Test
    @DisplayName("测试两种单号格式不同")
    void testDifferentFormats() {
        String requestNo = RequestNoGenerator.generate();
        String inventoryNo = RequestNoGenerator.generateInventoryNo();

        assertTrue(requestNo.startsWith("REQ-"));
        assertTrue(inventoryNo.startsWith("INV-"));
        assertNotEquals(requestNo.substring(0, 4), inventoryNo.substring(0, 4));
    }
}
