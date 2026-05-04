package com.zq.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.asset.enums.AssetStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("asset")
public class Asset {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String assetCode;

    private String name;

    private Long categoryId;

    private String brand;

    private String model;

    private String serialNumber;

    private String specification;

    private LocalDate purchaseDate;

    private BigDecimal purchasePrice;

    private BigDecimal currentValue;

    private LocalDate warrantyExpiry;

    private AssetStatus status;

    private String location;

    private byte[] qrCode;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
