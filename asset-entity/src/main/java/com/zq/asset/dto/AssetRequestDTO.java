package com.zq.asset.dto;

import com.zq.asset.enums.RequestCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssetRequestDTO {

    @NotNull(message = "资产类别不能为空")
    private Long categoryId;

    @NotNull(message = "申请类型不能为空")
    private RequestCategory category;

    @NotBlank(message = "用途不能为空")
    private String purpose;

    private String specification;

    private boolean acceptUsed;
}
