package ru.javalaboratory1.lab.service;

import ru.javalaboratory1.lab.storage.FileStorage;
import ru.javalaboratory1.lab.storage.FileValidator;
import ru.javalaboratory1.lab.storage.LabData;

import java.nio.file.Path;

/**
 * Связывает три сервиса предметной области с файловым слоем.
 * CLI и UI вызывают именно его методы — они не работают с файлом напрямую.
 */
public class LabService {

    private final ReagentService reagentService;
    private final ReagentBatchService batchService;
    private final StockMoveService moveService;
    private final FileStorage fileStorage;
    private final FileValidator fileValidator;

    public LabService(ReagentService reagentService,
                      ReagentBatchService batchService,
                      StockMoveService moveService) {
        this.reagentService = reagentService;
        this.batchService = batchService;
        this.moveService = moveService;
        this.fileStorage = new FileStorage();
        this.fileValidator = new FileValidator();
    }

    /** Сохраняет все данные из памяти в XML-файл по указанному пути. */
    public void saveToFile(Path path) {
        LabData data = new LabData();
        data.setReagents(reagentService.listAll());
        data.setBatches(batchService.listAll());
        data.setMoves(moveService.listAll());
        fileStorage.save(data, path);
    }

    /**
     * Загружает данные из XML-файла и полностью заменяет ими данные в памяти.
     *
     * Загрузка атомарна: файл сначала полностью читается и проверяется
     * (структура, типы, ограничения полей, целостность ссылок), и только
     * если ошибок нет — данные в памяти заменяются. При любой ошибке
     * бросается FileLoadException, а прежние данные остаются нетронутыми.
     */
    public void loadFromFile(Path path) {
        LabData data = fileStorage.load(path);
        fileValidator.validate(data);
        reagentService.replaceAll(data.getReagents());
        batchService.replaceAll(data.getBatches());
        moveService.replaceAll(data.getMoves());
    }
}
