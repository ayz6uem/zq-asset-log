package com.zq.asset.dto;

import com.zq.asset.enums.InventoryRecordStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryRecordDTO {
    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    private String expectedLocation;
    private String actualLocation;

    @NotNull(message = "盘点状态不能为空")
    private InventoryRecordStatus status;

    private String remark;
}
