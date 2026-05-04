package com.zq.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.asset.enums.InventoryRecordStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("asset_inventory_record")
public class AssetInventoryRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long inventoryId;

    private Long assetId;

    private String expectedLocation;

    private String actualLocation;

    private InventoryRecordStatus status;

    private String remark;

    private Long checkerId;

    private LocalDateTime checkedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
