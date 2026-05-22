package ru.javalaboratory1.lab.cli;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class InputParser {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private InputParser() {}

    public static long parseLongArg(String value, String fieldName) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    fieldName + " должен быть целым числом, получено: '" + value + "'");
        }
    }

    public static int parseIntArg(String value, String fieldName) {
        try {
            int n = Integer.parseInt(value);
            if (n <= 0) {
                throw new IllegalArgumentException(
                        fieldName + " должен быть положительным числом, получено: " + value);
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    fieldName + " должен быть целым числом, получено: '" + value + "'");
        }
    }

    public static String formatDate(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC).toLocalDate().format(DATE_FORMATTER);
    }

    public static String formatQuantity(double qty) {
        if (qty % 1 == 0) {
            return String.valueOf((long) qty);
        }
        return String.valueOf(qty);
    }
}
