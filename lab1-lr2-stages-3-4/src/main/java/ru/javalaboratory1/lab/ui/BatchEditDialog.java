package ru.javalaboratory1.lab.ui;

import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import ru.javalaboratory1.lab.cli.InputParser;
import ru.javalaboratory1.lab.domain.BatchStatus;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.service.ReagentBatchService;

import java.util.Optional;

/**
 * Диалог изменения полей партии: метка, место хранения, срок годности, статус.
 * Каждое поле обновляется через batchService.updateField — той же логикой,
 * что и CLI-команда batch_update, без дублирования валидации в UI.
 */
public class BatchEditDialog {

    private final ReagentBatchService batchService;
    private final ReagentBatch batch;

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final TextField labelField = new TextField();
    private final TextField locationField = new TextField();
    private final TextField expiresField = new TextField();
    private final ChoiceBox<BatchStatus> statusBox = new ChoiceBox<>();

    public BatchEditDialog(ReagentBatchService batchService, ReagentBatch batch) {
        this.batchService = batchService;
        this.batch = batch;

        dialog.setTitle("Изменение партии #" + batch.getId());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        labelField.setText(batch.getLabel());
        locationField.setText(batch.getLocation());
        expiresField.setPromptText("YYYY-MM-DD, можно пусто");
        if (batch.getExpiresAt() != null) {
            expiresField.setText(InputParser.formatDate(batch.getExpiresAt()));
        }
        statusBox.getItems().addAll(BatchStatus.values());
        statusBox.setValue(batch.getStatus());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Метка:"), labelField);
        grid.addRow(1, new Label("Место хранения:"), locationField);
        grid.addRow(2, new Label("Срок годности:"), expiresField);
        grid.addRow(3, new Label("Статус:"), statusBox);
        dialog.getDialogPane().setContent(grid);
    }

    /** Показывает диалог. Возвращает true, если партия была изменена. */
    public boolean execute() {
        while (true) {
            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return false;
            }
            try {
                long id = batch.getId();
                batchService.updateField(id, "label", labelField.getText().trim());
                batchService.updateField(id, "location", locationField.getText().trim());
                batchService.updateField(id, "expiresAt", expiresField.getText().trim());
                batchService.updateField(id, "status", statusBox.getValue().name());
                return true;
            } catch (IllegalArgumentException e) {
                UiAlerts.error(e.getMessage());
            }
        }
    }
}
