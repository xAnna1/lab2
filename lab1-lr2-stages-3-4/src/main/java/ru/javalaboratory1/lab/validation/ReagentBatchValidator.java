package ru.javalaboratory1.lab.validation;

import ru.javalaboratory1.lab.domain.ReagentBatch;

public class ReagentBatchValidator {

    private ReagentBatchValidator() {}

    public static void validate(ReagentBatch batch) {
        ValidationUtils.requireNonEmpty(batch.getLabel(), "label", 64);
        validateQuantity(batch.getQuantityCurrent());
        if (batch.getUnit() == null) {
            throw new IllegalArgumentException("Единица измерения обязательна (G или ML)");
        }
        ValidationUtils.requireNonEmpty(batch.getLocation(), "location", 64);
    }

    private static void validateQuantity(double qty) {
        if (Double.isNaN(qty) || Double.isInfinite(qty) || qty < 0) {
            throw new IllegalArgumentException(
                    "Количество должно быть неотрицательным числом (получено: " + qty + ")");
        }
    }
}
