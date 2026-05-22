package ru.javalaboratory1.lab.service;

import ru.javalaboratory1.lab.domain.BatchStatus;
import ru.javalaboratory1.lab.domain.BatchUnit;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.domain.StockMoveType;
import ru.javalaboratory1.lab.validation.DateParser;
import ru.javalaboratory1.lab.validation.ReagentBatchValidator;
import ru.javalaboratory1.lab.validation.ValidationUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ReagentBatchService {

    private final ArrayList<ReagentBatch> batches = new ArrayList<>();
    private long nextId = 1;

    private final ReagentService reagentService;

    public ReagentBatchService(ReagentService reagentService) {
        this.reagentService = reagentService;
    }

    public long add(ReagentBatch batch) {
        reagentService.getById(batch.getReagentId());
        ReagentBatchValidator.validate(batch);
        Instant now = Instant.now();
        batch.setId(nextId++);
        batch.setOwnerUsername("SYSTEM");
        batch.setCreatedAt(now);
        batch.setUpdatedAt(now);
        if (batch.getStatus() == null) {
            batch.setStatus(BatchStatus.ACTIVE);
        }
        batches.add(batch);
        return batch.getId();
    }

    public ReagentBatch getById(long id) {
        for (ReagentBatch b : batches) {
            if (b.getId() == id) {
                return b;
            }
        }
        throw new IllegalArgumentException("Партия с id=" + id + " не найдена");
    }

    public List<ReagentBatch> listByReagent(long reagentId, boolean activeOnly) {
        List<ReagentBatch> result = new ArrayList<>();
        for (ReagentBatch b : batches) {
            if (b.getReagentId() == reagentId) {
                if (!activeOnly || b.getStatus() == BatchStatus.ACTIVE) {
                    result.add(b);
                }
            }
        }
        return result;
    }

    public List<ReagentBatch> listExpiringBefore(Instant before) {
        List<ReagentBatch> result = new ArrayList<>();
        for (ReagentBatch b : batches) {
            if (b.getExpiresAt() != null && b.getExpiresAt().isBefore(before)) {
                result.add(b);
            }
        }
        return result;
    }

    public void updateField(long id, String field, String value) {
        ReagentBatch batch = getById(id);
        switch (field) {
            case "location" -> {
                ValidationUtils.requireNonEmpty(value, "location", 64);
                batch.setLocation(value);
            }
            case "label" -> {
                ValidationUtils.requireNonEmpty(value, "label", 64);
                batch.setLabel(value);
            }
            case "expiresAt" -> {
                if (value.equalsIgnoreCase("null") || value.isEmpty()) {
                    batch.setExpiresAt(null);
                } else {
                    batch.setExpiresAt(DateParser.parseDate(value));
                }
            }
            case "status" -> {
                try {
                    BatchStatus status = BatchStatus.valueOf(value.toUpperCase());
                    batch.setStatus(status);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Недопустимое значение status: " + value + ". Допустимые: ACTIVE, ARCHIVED");
                }
            }
            default -> throw new IllegalArgumentException(
                    "Неизвестное поле: '" + field + "'. Допустимые: location, label, expiresAt, status");
        }
        batch.setUpdatedAt(Instant.now());
    }

    public void archive(long id) {
        ReagentBatch batch = getById(id);
        if (batch.getStatus() == BatchStatus.ARCHIVED) {
            throw new IllegalArgumentException("Партия #" + id + " уже архивирована");
        }
        batch.setStatus(BatchStatus.ARCHIVED);
        batch.setUpdatedAt(Instant.now());
    }

    public void applyMove(long batchId, StockMoveType type, double quantity) {
        ReagentBatch batch = getById(batchId);
        if (batch.getStatus() == BatchStatus.ARCHIVED) {
            throw new IllegalArgumentException(
                    "Нельзя выполнять движения по архивной партии #" + batchId);
        }
        if (type == StockMoveType.OUT && quantity > batch.getQuantityCurrent()) {
            throw new IllegalArgumentException(
                    "Недостаточно остатка: запрошено " + quantity
                            + ", доступно " + batch.getQuantityCurrent());
        }
        if (type == StockMoveType.IN) {
            batch.setQuantityCurrent(batch.getQuantityCurrent() + quantity);
        } else {
            batch.setQuantityCurrent(batch.getQuantityCurrent() - quantity);
        }
        batch.setUpdatedAt(Instant.now());
    }

    public BatchUnit getUnitForBatch(long batchId) {
        return getById(batchId).getUnit();
    }

    /** Все партии из памяти (копия списка) — для сохранения в файл. */
    public List<ReagentBatch> listAll() {
        return new ArrayList<>(batches);
    }

    /**
     * Полностью заменяет партии в памяти загруженными из файла.
     * Счётчик id сдвигается так, чтобы новые партии не конфликтовали с загруженными.
     */
    public void replaceAll(List<ReagentBatch> loaded) {
        batches.clear();
        batches.addAll(loaded);
        long maxId = 0;
        for (ReagentBatch batch : batches) {
            if (batch.getId() > maxId) {
                maxId = batch.getId();
            }
        }
        nextId = maxId + 1;
    }
}
