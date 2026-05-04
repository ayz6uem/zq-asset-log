package com.zq.asset.common.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AssetCodeGenerator {

    private AssetCodeGenerator() {
    }

    private static final DateTimeFormatter YEAR_FORMATTER = DateTimeFormatter.ofPattern("yyyy");

    public static String generate(String categoryCode, int sequence) {
        String year = LocalDate.now().format(YEAR_FORMATTER);
        String sequenceStr = String.format("%06d", sequence);
        return String.format("%s-%s-%s", categoryCode, year, sequenceStr);
    }

    public static String generate(String categoryCode, int year, int sequence) {
        String sequenceStr = String.format("%06d", sequence);
        return String.format("%s-%04d-%s", categoryCode, year, sequenceStr);
    }

    public static String generateFromDate(String categoryCode, LocalDate purchaseDate, int sequence) {
        String year = purchaseDate.format(YEAR_FORMATTER);
        String sequenceStr = String.format("%06d", sequence);
        return String.format("%s-%s-%s", categoryCode, year, sequenceStr);
    }
}
