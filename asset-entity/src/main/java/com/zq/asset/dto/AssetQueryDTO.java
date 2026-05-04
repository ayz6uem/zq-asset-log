package com.zq.asset.dto;

import com.zq.asset.enums.AssetStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AssetQueryDTO {
    private String assetCode;
    private String name;
    private Long categoryId;
    private AssetStatus status;
    private Long departmentId;
    private LocalDate purchaseDateStart;
    private LocalDate purchaseDateEnd;
    private Long current;
    private Long size;
}
