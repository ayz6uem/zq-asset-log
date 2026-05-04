package com.zq.asset.dto;

import com.zq.asset.enums.AssetCondition;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssetReturnDTO {

    @NotNull(message = "资产状态不能为空")
    private AssetCondition conditionOnReturn;

    private String returnRemark;
}
