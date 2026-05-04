package com.zq.asset.dto;

import com.zq.asset.enums.MaintenanceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MaintenanceCreateDTO {
    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    @NotNull(message = "维保类型不能为空")
    private MaintenanceType type;

    @NotBlank(message = "维保描述不能为空")
    private String description;

    private String vendor;
    private BigDecimal cost;
    private LocalDate startDate;
    private LocalDate endDate;
}
