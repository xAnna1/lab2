package ru.javalaboratory1.lab.cli.commands;

import ru.javalaboratory1.lab.cli.ConsoleIO;
import ru.javalaboratory1.lab.cli.InputParser;
import ru.javalaboratory1.lab.domain.BatchStatus;
import ru.javalaboratory1.lab.domain.BatchUnit;
import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.service.ReagentBatchService;
import ru.javalaboratory1.lab.service.ReagentService;
import ru.javalaboratory1.lab.validation.DateParser;

import java.time.Instant;
import java.util.List;

public class BatchCommands {

    private final ConsoleIO io;
    private final ReagentService reagentService;
    private final ReagentBatchService batchService;

    public BatchCommands(ConsoleIO io, ReagentService reagentService, ReagentBatchService batchService) {
        this.io = io;
        this.reagentService = reagentService;
        this.batchService = batchService;
    }

    public void runBatchAdd(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException("Укажите reagent_id: batch_add <reagent_id>");
        }
        long reagentId = InputParser.parseLongArg(parts[1], "reagent_id");
        reagentService.getById(reagentId);

        String label = io.readNonEmpty("Метка: ");
        double qty = io.readNonNegativeDouble("Начальное количество: ");
        BatchUnit unit = readBatchUnit();
        String location = io.readNonEmpty("Место хранения: ");
        String expiresStr = io.readLine("Срок годности (YYYY-MM-DD, можно пусто): ");

        Instant expiresAt = null;
        if (!expiresStr.isEmpty()) {
            expiresAt = DateParser.parseDate(expiresStr);
        }

        ReagentBatch batch = new ReagentBatch();
        batch.setReagentId(reagentId);
        batch.setLabel(label);
        batch.setQuantityCurrent(qty);
        batch.setUnit(unit);
        batch.setLocation(location);
        batch.setExpiresAt(expiresAt);
        batch.setStatus(BatchStatus.ACTIVE);

        long id = batchService.add(batch);
        io.println("OK batch_id=" + id);
    }

    private BatchUnit readBatchUnit() {
        while (true) {
            String input = io.readNonEmpty("Единица (G/ML): ").toUpperCase();
            try {
                return BatchUnit.valueOf(input);
            } catch (IllegalArgumentException e) {
                io.println("Допустимые значения: G, ML");
            }
        }
    }

    public void runBatchList(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException(
                    "Укажите reagent_id: batch_list <reagent_id> [--active]");
        }
        long reagentId = InputParser.parseLongArg(parts[1], "reagent_id");
        boolean activeOnly = false;
        for (int i = 2; i < parts.length; i++) {
            if ("--active".equals(parts[i])) {
                activeOnly = true;
            }
        }
        List<ReagentBatch> list = batchService.listByReagent(reagentId, activeOnly);
        if (list.isEmpty()) {
            io.println("Партии не найдены.");
            return;
        }
        for (ReagentBatch b : list) {
            String unit = b.getUnit().name().toLowerCase();
            io.println("#" + b.getId() + " " + b.getLabel()
                    + " | " + InputParser.formatQuantity(b.getQuantityCurrent()) + " " + unit
                    + " | " + b.getLocation()
                    + " | " + b.getStatus().name());
        }
    }

    public void runBatchShow(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException("Укажите batch_id: batch_show <batch_id>");
        }
        long batchId = InputParser.parseLongArg(parts[1], "batch_id");
        ReagentBatch batch = batchService.getById(batchId);
        Reagent reagent = reagentService.getById(batch.getReagentId());

        String unit = batch.getUnit().name().toLowerCase();
        String expires = (batch.getExpiresAt() != null)
                ? InputParser.formatDate(batch.getExpiresAt())
                : "не указан";

        io.println("Batch #" + batch.getId());
        io.println("reagent: " + reagent.getName());
        io.println("label: " + batch.getLabel());
        io.println("qty_current: " + InputParser.formatQuantity(batch.getQuantityCurrent()) + " " + unit);
        io.println("location: " + batch.getLocation());
        io.println("expires: " + expires);
        io.println("status: " + batch.getStatus().name());
    }

    public void runBatchUpdate(String[] parts) {
        if (parts.length < 3) {
            throw new IllegalArgumentException(
                    "Использование: batch_update <batch_id> field=value ...");
        }
        long batchId = InputParser.parseLongArg(parts[1], "batch_id");
        for (int i = 2; i < parts.length; i++) {
            String[] kv = parts[i].split("=", 2);
            if (kv.length != 2) {
                throw new IllegalArgumentException(
                        "Неверный формат '" + parts[i] + "'. Ожидается field=value");
            }
            batchService.updateField(batchId, kv[0], kv[1]);
        }
        io.println("OK");
    }

    public void runBatchArchive(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException("Укажите batch_id: batch_archive <batch_id>");
        }
        long batchId = InputParser.parseLongArg(parts[1], "batch_id");
        batchService.archive(batchId);
        io.println("OK batch_id=" + batchId + " архивирована");
    }
}
