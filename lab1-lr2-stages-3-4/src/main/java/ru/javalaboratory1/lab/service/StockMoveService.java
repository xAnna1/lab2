package ru.javalaboratory1.lab.service;

import ru.javalaboratory1.lab.domain.StockMove;
import ru.javalaboratory1.lab.validation.StockMoveValidator;
import ru.javalaboratory1.lab.validation.ValidationUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class StockMoveService {

    private final ArrayList<StockMove> moves = new ArrayList<>();
    private long nextId = 1;

    private final ReagentBatchService batchService;

    public StockMoveService(ReagentBatchService batchService) {
        this.batchService = batchService;
    }

    public long add(StockMove move) {
        StockMoveValidator.validate(move);
        move.setUnit(batchService.getUnitForBatch(move.getBatchId()));
        batchService.applyMove(move.getBatchId(), move.getType(), move.getQuantity());
        Instant now = Instant.now();
        move.setId(nextId++);
        move.setOwnerUsername("SYSTEM");
        if (move.getMovedAt() == null) {
            move.setMovedAt(now);
        }
        move.setCreatedAt(now);
        moves.add(move);
        return move.getId();
    }

    public StockMove getById(long id) {
        for (StockMove m : moves) {
            if (m.getId() == id) {
                return m;
            }
        }
        throw new IllegalArgumentException("Движение с id=" + id + " не найдено");
    }

    public List<StockMove> listByBatch(long batchId, int lastN) {
        batchService.getById(batchId);
        List<StockMove> result = new ArrayList<>();
        for (StockMove m : moves) {
            if (m.getBatchId() == batchId) {
                result.add(m);
            }
        }
        if (lastN > 0 && result.size() > lastN) {
            return new ArrayList<>(result.subList(result.size() - lastN, result.size()));
        }
        return result;
    }

    public void update(long id, String reason) {
        StockMove move = getById(id);
        ValidationUtils.requireMaxLength(reason, "reason", 128);
        move.setReason(reason);
    }

    public void remove(long id) {
        StockMove move = getById(id);
        moves.remove(move);
    }

    /** Все движения из памяти (копия списка) — для сохранения в файл. */
    public List<StockMove> listAll() {
        return new ArrayList<>(moves);
    }

    /**
     * Полностью заменяет движения в памяти загруженными из файла.
     * Счётчик id сдвигается так, чтобы новые движения не конфликтовали с загруженными.
     */
    public void replaceAll(List<StockMove> loaded) {
        moves.clear();
        moves.addAll(loaded);
        long maxId = 0;
        for (StockMove move : moves) {
            if (move.getId() > maxId) {
                maxId = move.getId();
            }
        }
        nextId = maxId + 1;
    }
}
