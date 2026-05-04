package com.zq.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryRecordStatus {
    MATCH("MATCH", "账实相符"),
    MISMATCH("MISMATCH", "位置不符"),
    MISSING("MISSING", "盘亏"),
    FOUND("FOUND", "盘盈");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static InventoryRecordStatus fromCode(String code) {
        for (InventoryRecordStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
