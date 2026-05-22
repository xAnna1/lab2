package ru.javalaboratory1.lab.ui;

import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;
import ru.javalaboratory1.lab.cli.InputParser;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.domain.StockMove;
import ru.javalaboratory1.lab.domain.StockMoveType;
import ru.javalaboratory1.lab.service.StockMoveService;

import java.util.List;
import java.util.Optional;

/**
 * Диалог добавления движения по складу (IN / OUT / DISCARD).
 * Партия выбирается из списка. Единица измерения берётся из партии
 * самим сервисом — в диалоге её вводить не нужно.
 */
public class MoveDialog {

    private final StockMoveService moveService;

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final ChoiceBox<ReagentBatch> batchBox = new ChoiceBox<>();
    private final ChoiceBox<StockMoveType> typeBox = new ChoiceBox<>();
    private final TextField quantityField = new TextField();
    private final TextField reasonField = new TextField();

    public MoveDialog(StockMoveService moveService, List<ReagentBatch> batches) {
        this.moveService = moveService;

        dialog.setTitle("Новое движение");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        batchBox.getItems().addAll(batches);
        batchBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ReagentBatch batch) {
                if (batch == null) {
                    return "";
                }
                return "#" + batch.getId() + " " + batch.getLabel()
                        + " (" + InputParser.formatQuantity(batch.getQuantityCurrent())
                        + " " + batch.getUnit().name().toLowerCase() + ")";
            }

            @Override
            public ReagentBatch fromString(String text) {
                return null;
            }
        });
        if (!batches.isEmpty()) {
            batchBox.getSelectionModel().selectFirst();
        }

        typeBox.getItems().addAll(StockMoveType.values());
        typeBox.getSelectionModel().selectFirst();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Партия:"), batchBox);
        grid.addRow(1, new Label("Тип:"), typeBox);
        grid.addRow(2, new Label("Количество:"), quantityField);
        grid.addRow(3, new Label("Причина:"), reasonField);
        dialog.getDialogPane().setContent(grid);
    }

    /** Показывает диалог. Возвращает true, если движение было добавлено. */
    public boolean execute() {
        while (true) {
            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return false;
            }
            try {
                ReagentBatch batch = batchBox.getValue();
                if (batch == null) {
                    throw new IllegalArgumentException("Выберите партию");
                }

                StockMove move = new StockMove();
                move.setBatchId(batch.getId());
                move.setType(typeBox.getValue());
                move.setQuantity(parseQuantity(quantityField.getText()));
                String reason = reasonField.getText().trim();
                move.setReason(reason.isEmpty() ? null : reason);

                moveService.add(move);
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
}
