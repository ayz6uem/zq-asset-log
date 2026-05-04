package com.zq.asset.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RequestRejectDTO {
    @NotBlank(message = "驳回原因不能为空")
    private String rejectReason;
}
