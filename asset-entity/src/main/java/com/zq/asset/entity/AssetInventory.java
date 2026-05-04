package com.zq.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.asset.enums.InventoryStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("asset_inventory")
public class AssetInventory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String inventoryNo;

    private String name;

    private InventoryStatus status;

    private LocalDate plannedDate;

    private LocalDate actualStartDate;

    private LocalDate actualEndDate;

    private Long creatorId;

    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
