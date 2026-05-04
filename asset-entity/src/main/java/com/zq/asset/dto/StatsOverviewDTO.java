package com.zq.asset.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class StatsOverviewDTO {
    private Long totalAssets;
    private BigDecimal totalValue;
    private Long inStockCount;
    private Long inUseCount;
    private Long repairingCount;
    private Long scrappedCount;

    private List<Map<String, Object>> departmentAssetCount;
    private List<Map<String, Object>> categoryAssetCount;
    private List<Map<String, Object>> upcomingWarrantyAssets;
    private List<Map<String, Object>> depreciationTrend;
}
