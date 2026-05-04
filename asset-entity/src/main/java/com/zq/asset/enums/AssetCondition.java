package com.zq.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AssetCondition {
    EXCELLENT("EXCELLENT", "优秀"),
    GOOD("GOOD", "良好"),
    FAIR("FAIR", "一般"),
    POOR("POOR", "较差");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static AssetCondition fromCode(String code) {
        for (AssetCondition condition : values()) {
            if (condition.code.equals(code)) {
                return condition;
            }
        }
        return null;
    }

    public boolean needsMaintenance() {
        return this == FAIR || this == POOR;
    }
}
