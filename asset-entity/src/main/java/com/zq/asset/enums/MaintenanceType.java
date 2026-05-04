package com.zq.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MaintenanceType {
    SCHEDULED("SCHEDULED", "定期保养"),
    REPAIR("REPAIR", "维修"),
    UPGRADE("UPGRADE", "升级");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static MaintenanceType fromCode(String code) {
        for (MaintenanceType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
