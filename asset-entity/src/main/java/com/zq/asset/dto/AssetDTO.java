package com.zq.asset.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AssetDTO {

    @NotBlank(message = "资产名称不能为空")
    private String name;

    @NotNull(message = "资产类别不能为空")
    private Long categoryId;

    private String brand;
    private String model;
    private String serialNumber;
    private String specification;

    @NotNull(message = "购入日期不能为空")
    private LocalDate purchaseDate;

    @NotNull(message = "购入价格不能为空")
    private BigDecimal purchasePrice;

    private LocalDate warrantyExpiry;
    private String location;
}
