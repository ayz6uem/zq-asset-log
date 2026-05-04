package com.zq.asset.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class InventoryCreateDTO {
    @NotBlank(message = "盘点任务名称不能为空")
    private String name;

    private LocalDate plannedDate;
    private String remark;
}
