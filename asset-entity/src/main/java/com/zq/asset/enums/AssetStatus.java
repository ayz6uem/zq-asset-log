package com.zq.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AssetStatus {
    IN_STOCK("IN_STOCK", "在库"),
    IN_USE("IN_USE", "在用"),
    REPAIRING("REPAIRING", "维修中"),
    SCRAPPED("SCRAPPED", "已报废"),
    LOST("LOST", "已丢失");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static AssetStatus fromCode(String code) {
        for (AssetStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
