package ru.javalaboratory1.lab.validation;

import ru.javalaboratory1.lab.domain.Reagent;

public class ReagentValidator {

    private ReagentValidator() {}

    public static void validate(Reagent reagent) {
        ValidationUtils.requireNonEmpty(reagent.getName(), "name", 128);
        ValidationUtils.requireMaxLength(reagent.getFormula(), "formula", 32);
        ValidationUtils.requireMaxLength(reagent.getCas(), "cas", 32);
        ValidationUtils.requireMaxLength(reagent.getHazardClass(), "hazardClass", 32);
    }
}
