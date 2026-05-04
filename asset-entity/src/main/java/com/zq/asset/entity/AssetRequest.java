package com.zq.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.asset.enums.RequestCategory;
import com.zq.asset.enums.RequestStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("asset_request")
public class AssetRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String requestNo;

    private Long requesterId;

    private Long departmentId;

    private RequestCategory category;

    private String purpose;

    private String specification;

    private RequestStatus status;

    private Long approverId;

    private String rejectReason;

    private LocalDateTime createdAt;

    private LocalDateTime submittedAt;

    private LocalDateTime approvedAt;

    private LocalDateTime fulfilledAt;

    private LocalDateTime updatedAt;
}
