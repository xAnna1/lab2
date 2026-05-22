package ru.javalaboratory1.lab.ui;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ru.javalaboratory1.lab.cli.InputParser;
import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.domain.StockMove;
import ru.javalaboratory1.lab.service.LabService;
import ru.javalaboratory1.lab.service.ReagentBatchService;
import ru.javalaboratory1.lab.service.ReagentService;
import ru.javalaboratory1.lab.service.StockMoveService;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

/**
 * Главное окно графического интерфейса (JavaFX), вариант master-detail.
 *
 * Слева — список объектов выбранной сущности (master), справа — подробности
 * выбранного объекта (detail). Сущность переключается выпадающим списком.
 *
 * Важное требование ТЗ: интерфейс НЕ обновляется автоматически.
 * Список перечитывается из сервисов только по кнопке «Обновить»
 * (и один раз при старте окна, чтобы было что показать).
 *
 * Вся доменная логика и валидация остаются в сервисах — UI только
 * вызывает их методы и показывает результат либо понятную ошибку.
 */
public class MainApp extends Application {

    private static final String REAGENTS = "Реактивы";
    private static final String BATCHES = "Партии";
    private static final String MOVES = "Движения";

    private final ReagentService reagentService = new ReagentService();
    private final ReagentBatchService batchService = new ReagentBatchService(reagentService);
    private final StockMoveService moveService = new StockMoveService(batchService);
    private final LabService labService =
            new LabService(reagentService, batchService, moveService);

    private Stage stage;
    private ChoiceBox<String> entityBox;
    private ListView<Object> masterList;
    private TextArea detailArea;
    private Label statusLabel;
    private Button addButton;
    private Button editButton;
    private Button archiveButton;
    private Button saveButton;
    private Button loadButton;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        entityBox = new ChoiceBox<>();
        entityBox.getItems().addAll(REAGENTS, BATCHES, MOVES);
        entityBox.setValue(REAGENTS);

        Button refreshButton = new Button("Обновить");
        addButton = new Button("Добавить");
        editButton = new Button("Изменить");
        archiveButton = new Button("Архивировать партию");
        saveButton = new Button("Сохранить в файл...");
        loadButton = new Button("Загрузить из файла...");

        ToolBar toolBar = new ToolBar(
                new Label("Сущность:"), entityBox,
                new Separator(), refreshButton,
                new Separator(), addButton, editButton, archiveButton,
                new Separator(), saveButton, loadButton);

        masterList = new ListView<>();
        masterList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatRow(item));
            }
        });

        detailArea = new TextArea();
        detailArea.setEditable(false);
        detailArea.setWrapText(true);

        SplitPane splitPane = new SplitPane(masterList, detailArea);
        splitPane.setDividerPositions(0.42);

        statusLabel = new Label("Готово.");
        HBox statusBar = new HBox(statusLabel);
        statusBar.setPadding(new Insets(5, 10, 5, 10));

        BorderPane root = new BorderPane();
        root.setTop(toolBar);
        root.setCenter(splitPane);
        root.setBottom(statusBar);

        // Обработчики событий
        refreshButton.setOnAction(e -> refresh());
        entityBox.valueProperty().addListener((obs, oldValue, newValue) -> refresh());
        masterList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> {
                    showDetail(newValue);
                    updateButtons();
                });
        addButton.setOnAction(e -> onAdd());
        editButton.setOnAction(e -> onEdit());
        archiveButton.setOnAction(e -> onArchive());
        saveButton.setOnAction(e -> onSave());
        loadButton.setOnAction(e -> onLoad());

        Scene scene = new Scene(root, 820, 520);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Учёт реактивов и склада — ЛР2");
        primaryStage.show();

        loadStartupFile();
        refresh();
    }

    /** Если при запуске указан путь к файлу — пробуем загрузить его. */
    private void loadStartupFile() {
        List<String> args = getParameters().getRaw();
        if (args.isEmpty()) {
            return;
        }
        Path path = Path.of(args.get(0));
        try {
            labService.loadFromFile(path);
            statusLabel.setText("Данные загружены из файла: " + path);
        } catch (RuntimeException e) {
            UiAlerts.error(message(e));
            statusLabel.setText("Запуск с пустыми данными.");
        }
    }

    // ---------- Master-detail ----------

    /** Перечитывает данные выбранной сущности из сервиса и перерисовывает список. */
    private void refresh() {
        String entity = entityBox.getValue();
        List<?> items;
        if (REAGENTS.equals(entity)) {
            items = reagentService.listAll();
        } else if (BATCHES.equals(entity)) {
            items = batchService.listAll();
        } else {
            items = moveService.listAll();
        }
        masterList.getItems().setAll(items);
        masterList.getSelectionModel().clearSelection();
        showDetail(null);
        updateButtons();
        statusLabel.setText("Список обновлён: " + entity + " (" + items.size() + ")");
    }

    private void showDetail(Object item) {
        detailArea.setText(item == null ? "" : formatDetail(item));
    }

    private void updateButtons() {
        String entity = entityBox.getValue();
        boolean hasSelection = masterList.getSelectionModel().getSelectedItem() != null;
        editButton.setDisable(MOVES.equals(entity) || !hasSelection);
        archiveButton.setDisable(!BATCHES.equals(entity) || !hasSelection);
    }

    // ---------- Операции предметной области ----------

    private void onAdd() {
        String entity = entityBox.getValue();
        boolean changed;
        if (REAGENTS.equals(entity)) {
            changed = new ReagentDialog(reagentService, null).execute();
        } else if (BATCHES.equals(entity)) {
            List<Reagent> reagents = reagentService.listAll();
            if (reagents.isEmpty()) {
                UiAlerts.info("Сначала добавьте хотя бы один реактив.");
                return;
            }
            changed = new BatchDialog(batchService, reagents).execute();
        } else {
            List<ReagentBatch> batches = batchService.listAll();
            if (batches.isEmpty()) {
                UiAlerts.info("Сначала добавьте хотя бы одну партию.");
                return;
            }
            changed = new MoveDialog(moveService, batches).execute();
        }
        if (changed) {
            statusLabel.setText("Объект добавлен. Нажмите «Обновить», чтобы увидеть изменения.");
        }
    }

    private void onEdit() {
        Object selected = masterList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        boolean changed = false;
        if (selected instanceof Reagent reagent) {
            changed = new ReagentDialog(reagentService, reagent).execute();
        } else if (selected instanceof ReagentBatch batch) {
            changed = new BatchEditDialog(batchService, batch).execute();
        }
        if (changed) {
            statusLabel.setText("Объект изменён. Нажмите «Обновить», чтобы увидеть изменения.");
        }
    }

    private void onArchive() {
        Object selected = masterList.getSelectionModel().getSelectedItem();
        if (!(selected instanceof ReagentBatch batch)) {
            return;
        }
        try {
            batchService.archive(batch.getId());
            statusLabel.setText("Партия #" + batch.getId()
                    + " архивирована. Нажмите «Обновить», чтобы увидеть изменения.");
        } catch (IllegalArgumentException e) {
            UiAlerts.error(e.getMessage());
        }
    }

    // ---------- Сохранение и загрузка ----------

    private void onSave() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить данные в XML-файл");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("XML-файлы", "*.xml"));
        chooser.setInitialFileName("data.xml");
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }
        Path path = file.toPath();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                labService.saveToFile(path);
                return null;
            }
        };
        setBusy(true, "Сохранение...");
        task.setOnSucceeded(e -> {
            setBusy(false, "Данные сохранены в файл: " + path);
        });
        task.setOnFailed(e -> {
            setBusy(false, "Сохранение не удалось.");
            UiAlerts.error(message(task.getException()));
        });
        new Thread(task).start();
    }

    private void onLoad() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Загрузить данные из XML-файла");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("XML-файлы", "*.xml"));
        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }
        Path path = file.toPath();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                labService.loadFromFile(path);
                return null;
            }
        };
        setBusy(true, "Загрузка...");
        task.setOnSucceeded(e -> {
            setBusy(false, "Данные загружены из файла: " + path
                    + ". Нажмите «Обновить», чтобы увидеть изменения.");
        });
        task.setOnFailed(e -> {
            setBusy(false, "Загрузка не удалась — данные в памяти не изменены.");
            UiAlerts.error(message(task.getException()));
        });
        new Thread(task).start();
    }

    /**
     * Блокирует управление на время операции с файлом, чтобы фоновый поток
     * сохранения/загрузки не пересекался с изменением данных из интерфейса.
     */
    private void setBusy(boolean busy, String status) {
        saveButton.setDisable(busy);
        loadButton.setDisable(busy);
        addButton.setDisable(busy);
        entityBox.setDisable(busy);
        if (busy) {
            editButton.setDisable(true);
            archiveButton.setDisable(true);
        } else {
            updateButtons();
        }
        statusLabel.setText(status);
    }

    private String message(Throwable error) {
        if (error != null && error.getMessage() != null) {
            return error.getMessage();
        }
        return "Неизвестная ошибка при работе с файлом.";
    }

    // ---------- Форматирование для master и detail ----------

    private String formatRow(Object item) {
        if (item instanceof Reagent reagent) {
            String formula = reagent.getFormula() != null ? " (" + reagent.getFormula() + ")" : "";
            return "#" + reagent.getId() + " " + reagent.getName() + formula;
        }
        if (item instanceof ReagentBatch batch) {
            return "#" + batch.getId() + " " + batch.getLabel()
                    + " | " + InputParser.formatQuantity(batch.getQuantityCurrent())
                    + " " + batch.getUnit().name().toLowerCase()
                    + " | " + batch.getLocation()
                    + " | " + batch.getStatus().name();
        }
        if (item instanceof StockMove move) {
            String reason = (move.getReason() != null && !move.getReason().isEmpty())
                    ? move.getReason() : "-";
            return "#" + move.getId() + " " + move.getType().name()
                    + " " + InputParser.formatQuantity(move.getQuantity())
                    + " " + move.getUnit().name().toLowerCase()
                    + " | " + InputParser.formatDate(move.getMovedAt())
                    + " | " + reason;
        }
        return String.valueOf(item);
    }

    private String formatDetail(Object item) {
        if (item instanceof Reagent reagent) {
            return "Реактив #" + reagent.getId() + "\n"
                    + "Название: " + reagent.getName() + "\n"
                    + "Формула: " + orDash(reagent.getFormula()) + "\n"
                    + "CAS: " + orDash(reagent.getCas()) + "\n"
                    + "Класс опасности: " + orDash(reagent.getHazardClass()) + "\n"
                    + "Владелец: " + reagent.getOwnerUsername() + "\n"
                    + "Создан: " + reagent.getCreatedAt() + "\n"
                    + "Изменён: " + reagent.getUpdatedAt();
        }
        if (item instanceof ReagentBatch batch) {
            String reagentName;
            try {
                reagentName = reagentService.getById(batch.getReagentId()).getName();
            } catch (IllegalArgumentException e) {
                reagentName = "(реактив не найден)";
            }
            String expires = batch.getExpiresAt() != null
                    ? InputParser.formatDate(batch.getExpiresAt()) : "не указан";
            return "Партия #" + batch.getId() + "\n"
                    + "Реактив: #" + batch.getReagentId() + " " + reagentName + "\n"
                    + "Метка: " + batch.getLabel() + "\n"
                    + "Количество: " + InputParser.formatQuantity(batch.getQuantityCurrent())
                    + " " + batch.getUnit().name().toLowerCase() + "\n"
                    + "Место хранения: " + batch.getLocation() + "\n"
                    + "Срок годности: " + expires + "\n"
                    + "Статус: " + batch.getStatus().name() + "\n"
                    + "Владелец: " + batch.getOwnerUsername() + "\n"
                    + "Создана: " + batch.getCreatedAt() + "\n"
                    + "Изменена: " + batch.getUpdatedAt();
        }
        if (item instanceof StockMove move) {
            return "Движение #" + move.getId() + "\n"
                    + "Партия: #" + move.getBatchId() + "\n"
                    + "Тип: " + move.getType().name() + "\n"
                    + "Количество: " + InputParser.formatQuantity(move.getQuantity())
                    + " " + move.getUnit().name().toLowerCase() + "\n"
                    + "Причина: " + orDash(move.getReason()) + "\n"
                    + "Владелец: " + move.getOwnerUsername() + "\n"
                    + "Время операции: " + move.getMovedAt() + "\n"
                    + "Создано: " + move.getCreatedAt();
        }
        return String.valueOf(item);
    }

    private String orDash(String value) {
        return (value == null || value.isEmpty()) ? "—" : value;
    }
}
