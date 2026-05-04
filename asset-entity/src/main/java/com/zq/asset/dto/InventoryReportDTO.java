package com.zq.asset.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class InventoryReportDTO {
    private Long inventoryId;
    private String inventoryNo;
    private String inventoryName;

    private Long totalAssets;
    private Long matchCount;
    private Long mismatchCount;
    private Long missingCount;
    private Long foundCount;

    private List<Map<String, Object>> mismatchList;
    private List<Map<String, Object>> missingList;
    private List<Map<String, Object>> foundList;
}
