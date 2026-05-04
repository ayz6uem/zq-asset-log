package com.zq.asset.dto;

import com.zq.asset.enums.RequestStatus;
import lombok.Data;

@Data
public class AssetRequestQueryDTO {
    private Long requesterId;
    private RequestStatus status;
    private Long current;
    private Long size;
}
