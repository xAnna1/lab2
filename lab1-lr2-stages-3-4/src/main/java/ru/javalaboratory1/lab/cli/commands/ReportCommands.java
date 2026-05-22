package ru.javalaboratory1.lab.cli.commands;

import ru.javalaboratory1.lab.cli.ConsoleIO;
import ru.javalaboratory1.lab.cli.InputParser;
import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.service.ReagentBatchService;
import ru.javalaboratory1.lab.service.ReagentService;
import ru.javalaboratory1.lab.validation.DateParser;

import java.time.Instant;
import java.util.List;

public class ReportCommands {

    private final ConsoleIO io;
    private final ReagentService reagentService;
    private final ReagentBatchService batchService;

    public ReportCommands(ConsoleIO io, ReagentService reagentService, ReagentBatchService batchService) {
        this.io = io;
        this.reagentService = reagentService;
        this.batchService = batchService;
    }

    public void runStockReport(String[] parts) {
        Instant before = Instant.now();
        for (int i = 1; i < parts.length - 1; i++) {
            if ("--expires-before".equals(parts[i])) {
                before = DateParser.parseDate(parts[i + 1]);
            }
        }
        List<ReagentBatch> batches = batchService.listExpiringBefore(before);
        if (batches.isEmpty()) {
            io.println("Просроченных партий не найдено.");
            return;
        }
        io.println("=== Просрочка ===");
        for (ReagentBatch b : batches) {
            Reagent reagent = reagentService.getById(b.getReagentId());
            String unit = b.getUnit().name().toLowerCase();
            String expires = (b.getExpiresAt() != null) ? InputParser.formatDate(b.getExpiresAt()) : "—";
            io.println("#" + b.getId() + " " + b.getLabel()
                    + " | reagent: " + reagent.getName()
                    + " | " + InputParser.formatQuantity(b.getQuantityCurrent()) + " " + unit
                    + " | expires: " + expires
                    + " | " + b.getLocation()
                    + " | " + b.getStatus().name());
        }
    }
}
