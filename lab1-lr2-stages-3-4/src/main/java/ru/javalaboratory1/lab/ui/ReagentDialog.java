package ru.javalaboratory1.lab.ui;

import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.service.ReagentService;

import java.util.Optional;

/**
 * Диалог добавления или изменения реактива.
 * Доменную валидацию выполняет сервис — диалог только собирает поля
 * и показывает понятную ошибку, если сервис её отклонил.
 */
public class ReagentDialog {

    private final ReagentService reagentService;
    private final Reagent existing;

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final TextField nameField = new TextField();
    private final TextField formulaField = new TextField();
    private final TextField casField = new TextField();
    private final TextField hazardField = new TextField();

    /** existing == null — режим добавления; иначе — режим изменения. */
    public ReagentDialog(ReagentService reagentService, Reagent existing) {
        this.reagentService = reagentService;
        this.existing = existing;

        dialog.setTitle(existing == null ? "Новый реактив" : "Изменение реактива #" + existing.getId());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (existing != null) {
            nameField.setText(existing.getName());
            formulaField.setText(existing.getFormula() == null ? "" : existing.getFormula());
            casField.setText(existing.getCas() == null ? "" : existing.getCas());
            hazardField.setText(existing.getHazardClass() == null ? "" : existing.getHazardClass());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Название:"), nameField);
        grid.addRow(1, new Label("Формула:"), formulaField);
        grid.addRow(2, new Label("CAS:"), casField);
        grid.addRow(3, new Label("Класс опасности:"), hazardField);
        dialog.getDialogPane().setContent(grid);
    }

    /**
     * Показывает диалог. Возвращает true, если реактив был добавлен или изменён.
     * При ошибке валидации показывает Alert и оставляет диалог открытым.
     */
    public boolean execute() {
        while (true) {
            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return false;
            }
            try {
                String name = nameField.getText().trim();
                String formula = emptyToNull(formulaField.getText());
                String cas = emptyToNull(casField.getText());
                String hazard = emptyToNull(hazardField.getText());

                if (existing == null) {
                    Reagent reagent = new Reagent();
                    reagent.setName(name);
                    reagent.setFormula(formula);
                    reagent.setCas(cas);
                    reagent.setHazardClass(hazard);
                    reagentService.add(reagent);
                } else {
                    reagentService.update(existing.getId(), name, formula, cas, hazard);
                }
                return true;
            } catch (IllegalArgumentException e) {
                UiAlerts.error(e.getMessage());
            }
        }
    }

    private String emptyToNull(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
