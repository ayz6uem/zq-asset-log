package com.zq.asset.dto;

import com.zq.asset.enums.AssetCondition;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AssetAssignDTO {

    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    @NotNull(message = "预计归还日期不能为空")
    private LocalDate expectedReturnAt;

    private AssetCondition conditionOnAssign;
}
