package com.zq.asset.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class RequestNoGenerator {

    private RequestNoGenerator() {
    }

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public static String generate() {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "REQ-" + timestamp + "-" + random;
    }

    public static String generateInventoryNo() {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        return "INV-" + timestamp + "-" + random;
    }
}
