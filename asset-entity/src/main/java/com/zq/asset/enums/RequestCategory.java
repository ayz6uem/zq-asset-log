package com.zq.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RequestCategory {
    NEW_PURCHASE("NEW_PURCHASE", "新购"),
    REUSE("REUSE", "领用"),
    REPLACEMENT("REPLACEMENT", "更换"),
    RETURN("RETURN", "归还");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static RequestCategory fromCode(String code) {
        for (RequestCategory category : values()) {
            if (category.code.equals(code)) {
                return category;
            }
        }
        return null;
    }
}
