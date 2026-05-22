package ru.javalaboratory1.lab.cli.commands;

import ru.javalaboratory1.lab.cli.ConsoleIO;
import ru.javalaboratory1.lab.cli.InputParser;
import ru.javalaboratory1.lab.domain.StockMove;
import ru.javalaboratory1.lab.domain.StockMoveType;
import ru.javalaboratory1.lab.service.StockMoveService;

import java.util.List;

public class MoveCommands {

    private final ConsoleIO io;
    private final StockMoveService moveService;

    public MoveCommands(ConsoleIO io, StockMoveService moveService) {
        this.io = io;
        this.moveService = moveService;
    }

    public void runMoveAdd(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException("Укажите batch_id: move_add <batch_id>");
        }
        long batchId = InputParser.parseLongArg(parts[1], "batch_id");

        StockMoveType type = readMoveType();
        double quantity = io.readPositiveDouble("Количество: ");
        String reason = io.readLine("Причина (можно пусто): ");

        StockMove move = new StockMove();
        move.setBatchId(batchId);
        move.setType(type);
        move.setQuantity(quantity);
        move.setReason(reason.isEmpty() ? null : reason);

        long id = moveService.add(move);
        io.println("OK move_id=" + id);
    }

    private StockMoveType readMoveType() {
        while (true) {
            String input = io.readNonEmpty("Тип (IN/OUT/DISCARD): ").toUpperCase();
            try {
                return StockMoveType.valueOf(input);
            } catch (IllegalArgumentException e) {
                io.println("Допустимые значения: IN, OUT, DISCARD");
            }
        }
    }

    public void runMoveList(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException(
                    "Укажите batch_id: move_list <batch_id> [--last N]");
        }
        long batchId = InputParser.parseLongArg(parts[1], "batch_id");
        int lastN = -1;
        for (int i = 2; i < parts.length - 1; i++) {
            if ("--last".equals(parts[i])) {
                lastN = InputParser.parseIntArg(parts[i + 1], "N");
            }
        }
        List<StockMove> list = moveService.listByBatch(batchId, lastN);
        if (list.isEmpty()) {
            io.println("Движений не найдено.");
            return;
        }
        for (StockMove m : list) {
            String unit = m.getUnit().name().toLowerCase();
            String reason = (m.getReason() != null && !m.getReason().isEmpty())
                    ? m.getReason() : "-";
            io.println("#" + m.getId() + " " + m.getType().name()
                    + " " + InputParser.formatQuantity(m.getQuantity()) + " " + unit
                    + " | " + InputParser.formatDate(m.getMovedAt())
                    + " | " + reason);
        }
    }
}
