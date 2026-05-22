package ru.javalaboratory1.lab.storage;

import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.domain.StockMove;
import ru.javalaboratory1.lab.validation.ReagentBatchValidator;
import ru.javalaboratory1.lab.validation.ReagentValidator;
import ru.javalaboratory1.lab.validation.StockMoveValidator;

import java.util.HashSet;
import java.util.Set;

/**
 * Смысловая проверка уже разобранного снимка данных.
 * Отвечает за уровни проверки 3 и 4 из ТЗ:
 *   3) соблюдены ограничения полей (те же правила, что в валидаторах ЛР1);
 *   4) целостность ссылок между сущностями и уникальность id.
 *
 * При любой проблеме бросает {@link FileLoadException} с понятным сообщением.
 */
public class FileValidator {

    public void validate(LabData data) {
        validateReagents(data);
        validateBatches(data);
        validateMoves(data);
    }

    private void validateReagents(LabData data) {
        Set<Long> ids = new HashSet<>();
        for (Reagent reagent : data.getReagents()) {
            if (!ids.add(reagent.getId())) {
                throw new FileLoadException(
                        "Ошибка загрузки: повторяющийся id=" + reagent.getId() + " среди реактивов");
            }
            try {
                ReagentValidator.validate(reagent);
            } catch (IllegalArgumentException e) {
                throw new FileLoadException("Ошибка загрузки: реактив id=" + reagent.getId()
                        + " — " + e.getMessage());
            }
        }
    }

    private void validateBatches(LabData data) {
        Set<Long> reagentIds = collectReagentIds(data);
        Set<Long> ids = new HashSet<>();
        for (ReagentBatch batch : data.getBatches()) {
            if (!ids.add(batch.getId())) {
                throw new FileLoadException(
                        "Ошибка загрузки: повторяющийся id=" + batch.getId() + " среди партий");
            }
            try {
                ReagentBatchValidator.validate(batch);
            } catch (IllegalArgumentException e) {
                throw new FileLoadException("Ошибка загрузки: партия id=" + batch.getId()
                        + " — " + e.getMessage());
            }
            if (!reagentIds.contains(batch.getReagentId())) {
                throw new FileLoadException("Ошибка загрузки: партия id=" + batch.getId()
                        + " ссылается на несуществующий реактив reagentId=" + batch.getReagentId());
            }
        }
    }

    private void validateMoves(LabData data) {
        Set<Long> batchIds = collectBatchIds(data);
        Set<Long> ids = new HashSet<>();
        for (StockMove move : data.getMoves()) {
            if (!ids.add(move.getId())) {
                throw new FileLoadException(
                        "Ошибка загрузки: повторяющийся id=" + move.getId() + " среди движений");
            }
            try {
                StockMoveValidator.validate(move);
            } catch (IllegalArgumentException e) {
                throw new FileLoadException("Ошибка загрузки: движение id=" + move.getId()
                        + " — " + e.getMessage());
            }
            if (!batchIds.contains(move.getBatchId())) {
                throw new FileLoadException("Ошибка загрузки: движение id=" + move.getId()
                        + " ссылается на несуществующую партию batchId=" + move.getBatchId());
            }
        }
    }

    private Set<Long> collectReagentIds(LabData data) {
        Set<Long> ids = new HashSet<>();
        for (Reagent reagent : data.getReagents()) {
            ids.add(reagent.getId());
        }
        return ids;
    }

    private Set<Long> collectBatchIds(LabData data) {
        Set<Long> ids = new HashSet<>();
        for (ReagentBatch batch : data.getBatches()) {
            ids.add(batch.getId());
        }
        return ids;
    }
}
