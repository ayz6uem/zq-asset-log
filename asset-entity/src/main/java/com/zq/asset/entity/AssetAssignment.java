package com.zq.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.asset.enums.AssetCondition;
import com.zq.asset.enums.AssignmentStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("asset_assignment")
public class AssetAssignment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long assetId;

    private Long requestId;

    private Long userId;

    private Long departmentId;

    private LocalDateTime assignedAt;

    private LocalDate expectedReturnAt;

    private LocalDateTime actualReturnAt;

    private AssignmentStatus status;

    private AssetCondition conditionOnAssign;

    private AssetCondition conditionOnReturn;

    private String returnRemark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
