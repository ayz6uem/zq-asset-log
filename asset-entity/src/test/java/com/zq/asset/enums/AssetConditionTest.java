package com.zq.asset.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("资产状况测试")
class AssetConditionTest {

    @Test
    @DisplayName("测试从代码获取枚举")
    void testFromCode() {
        assertEquals(AssetCondition.EXCELLENT, AssetCondition.fromCode("EXCELLENT"));
        assertEquals(AssetCondition.GOOD, AssetCondition.fromCode("GOOD"));
        assertEquals(AssetCondition.FAIR, AssetCondition.fromCode("FAIR"));
        assertEquals(AssetCondition.POOR, AssetCondition.fromCode("POOR"));
        assertNull(AssetCondition.fromCode("INVALID"));
    }

    @Test
    @DisplayName("测试是否需要维修判断")
    void testNeedsMaintenance() {
        assertFalse(AssetCondition.EXCELLENT.needsMaintenance());
        assertFalse(AssetCondition.GOOD.needsMaintenance());
        assertTrue(AssetCondition.FAIR.needsMaintenance());
        assertTrue(AssetCondition.POOR.needsMaintenance());
    }

    @Test
    @DisplayName("测试描述信息")
    void testGetDescription() {
        assertEquals("优秀", AssetCondition.EXCELLENT.getDescription());
        assertEquals("良好", AssetCondition.GOOD.getDescription());
        assertEquals("一般", AssetCondition.FAIR.getDescription());
        assertEquals("较差", AssetCondition.POOR.getDescription());
    }

    @Test
    @DisplayName("测试代码信息")
    void testGetCode() {
        assertEquals("EXCELLENT", AssetCondition.EXCELLENT.getCode());
        assertEquals("GOOD", AssetCondition.GOOD.getCode());
        assertEquals("FAIR", AssetCondition.FAIR.getCode());
        assertEquals("POOR", AssetCondition.POOR.getCode());
    }
}
