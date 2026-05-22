package ru.javalaboratory1.lab.ui;

import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;
import ru.javalaboratory1.lab.domain.BatchStatus;
import ru.javalaboratory1.lab.domain.BatchUnit;
import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.service.ReagentBatchService;
import ru.javalaboratory1.lab.validation.DateParser;

import java.util.List;
import java.util.Optional;

/**
 * Диалог добавления партии для существующего реактива.
 * Реактив выбирается из списка — это гарантирует корректную ссылку reagentId.
 */
public class BatchDialog {

    private final ReagentBatchService batchService;

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final ChoiceBox<Reagent> reagentBox = new ChoiceBox<>();
    private final TextField labelField = new TextField();
    private final TextField quantityField = new TextField();
    private final ChoiceBox<BatchUnit> unitBox = new ChoiceBox<>();
    private final TextField locationField = new TextField();
    private final TextField expiresField = new TextField();

    public BatchDialog(ReagentBatchService batchService, List<Reagent> reagents) {
        this.batchService = batchService;

        dialog.setTitle("Новая партия");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        reagentBox.getItems().addAll(reagents);
        reagentBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Reagent reagent) {
                return reagent == null ? "" : "#" + reagent.getId() + " " + reagent.getName();
            }

            @Override
            public Reagent fromString(String text) {
                return null;
            }
        });
        if (!reagents.isEmpty()) {
            reagentBox.getSelectionModel().selectFirst();
        }

        unitBox.getItems().addAll(BatchUnit.values());
        unitBox.getSelectionModel().selectFirst();

        expiresField.setPromptText("YYYY-MM-DD, можно пусто");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Реактив:"), reagentBox);
        grid.addRow(1, new Label("Метка:"), labelField);
        grid.addRow(2, new Label("Начальное количество:"), quantityField);
        grid.addRow(3, new Label("Единица:"), unitBox);
        grid.addRow(4, new Label("Место хранения:"), locationField);
        grid.addRow(5, new Label("Срок годности:"), expiresField);
        dialog.getDialogPane().setContent(grid);
    }

    /** Показывает диалог. Возвращает true, если партия была добавлена. */
    public boolean execute() {
        while (true) {
            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return false;
            }
            try {
                Reagent reagent = reagentBox.getValue();
                if (reagent == null) {
                    throw new IllegalArgumentException("Выберите реактив");
                }

                ReagentBatch batch = new ReagentBatch();
                batch.setReagentId(reagent.getId());
                batch.setLabel(labelField.getText().trim());
                batch.setQuantityCurrent(parseQuantity(quantityField.getText()));
                batch.setUnit(unitBox.getValue());
                batch.setLocation(locationField.getText().trim());
                batch.setExpiresAt(parseExpires(expiresField.getText()));
                batch.setStatus(BatchStatus.ACTIVE);

                batchService.add(batch);
                return true;
            } catch (IllegalArgumentException e) {
                UiAlerts.error(e.getMessage());
            }
        }
    }

    private double parseQuantity(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Количество должно быть числом, получено: '" + text + "'");
        }
    }

    private java.time.Instant parseExpires(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return DateParser.parseDate(trimmed);
    }
}
