package ru.javalaboratory1.lab.validation;

import ru.javalaboratory1.lab.domain.StockMove;

public class StockMoveValidator {

    private StockMoveValidator() {}

    public static void validate(StockMove move) {
        if (move.getType() == null) {
            throw new IllegalArgumentException("Тип движения обязателен (IN, OUT или DISCARD)");
        }
        double qty = move.getQuantity();
        if (Double.isNaN(qty) || Double.isInfinite(qty) || qty <= 0) {
            throw new IllegalArgumentException(
                    "Количество должно быть положительным числом (получено: " + qty + ")");
        }
        ValidationUtils.requireMaxLength(move.getReason(), "reason", 128);
    }
}
