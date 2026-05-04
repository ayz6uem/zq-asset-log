package com.zq.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AssignmentStatus {
    ACTIVE("ACTIVE", "在用"),
    RETURNED("RETURNED", "已归还"),
    OVERDUE("OVERDUE", "已逾期");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static AssignmentStatus fromCode(String code) {
        for (AssignmentStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
