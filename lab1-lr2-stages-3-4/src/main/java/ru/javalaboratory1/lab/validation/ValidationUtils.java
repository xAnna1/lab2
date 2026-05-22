package ru.javalaboratory1.lab.validation;

public class ValidationUtils {

    private ValidationUtils() {}

    public static void requireNonEmpty(String value, String fieldName, int maxLen) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле '" + fieldName + "' обязательно для заполнения");
        }
        if (value.length() > maxLen) {
            throw new IllegalArgumentException(
                    "Поле '" + fieldName + "' не может превышать " + maxLen + " символов");
        }
    }

    public static void requireMaxLength(String value, String fieldName, int maxLen) {
        if (value != null && value.length() > maxLen) {
            throw new IllegalArgumentException(
                    "Поле '" + fieldName + "' не может превышать " + maxLen + " символов");
        }
    }
}
