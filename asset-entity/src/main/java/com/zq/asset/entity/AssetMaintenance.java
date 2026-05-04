package com.zq.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.asset.enums.MaintenanceStatus;
import com.zq.asset.enums.MaintenanceType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("asset_maintenance")
public class AssetMaintenance {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long assetId;

    private MaintenanceType type;

    private String description;

    private String vendor;

    private BigDecimal cost;

    private LocalDate startDate;

    private LocalDate endDate;

    private MaintenanceStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
