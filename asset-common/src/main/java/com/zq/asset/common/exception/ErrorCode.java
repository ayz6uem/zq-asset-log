package com.zq.asset.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "bad request"),
    UNAUTHORIZED(401, "unauthorized"),
    FORBIDDEN(403, "forbidden"),
    NOT_FOUND(404, "not found"),
    INTERNAL_SERVER_ERROR(500, "internal server error"),

    ASSET_NOT_FOUND(1001, "asset not found"),
    ASSET_NOT_AVAILABLE(1002, "asset not available"),
    ASSET_ALREADY_ASSIGNED(1003, "asset already assigned"),
    ASSET_SCRAPPED(1004, "asset already scrapped"),

    REQUEST_NOT_FOUND(2001, "request not found"),
    REQUEST_INVALID_STATUS(2002, "invalid request status"),
    REQUEST_ALREADY_APPROVED(2003, "request already approved"),

    USER_NOT_FOUND(3001, "user not found"),
    DEPARTMENT_NOT_FOUND(3002, "department not found"),

    INVENTORY_NOT_FOUND(4001, "inventory not found"),
    INVENTORY_NOT_IN_PROGRESS(4002, "inventory not in progress"),

    QRCODE_GENERATE_FAILED(5001, "qrcode generate failed"),
    EXCEL_EXPORT_FAILED(5002, "excel export failed"),

    DEPRECIATION_CALCULATION_ERROR(6001, "depreciation calculation error"),
    ;

    private final Integer code;
    private final String message;
}
