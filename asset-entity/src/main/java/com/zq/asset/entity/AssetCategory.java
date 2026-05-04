package com.zq.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("asset_category")
public class AssetCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String categoryCode;

    private Long parentId;

    private String icon;

    private Integer depreciationYears;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
