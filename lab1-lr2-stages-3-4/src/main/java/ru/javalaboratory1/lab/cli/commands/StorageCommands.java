package ru.javalaboratory1.lab.cli.commands;

import ru.javalaboratory1.lab.cli.ConsoleIO;
import ru.javalaboratory1.lab.service.LabService;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * CLI-команды save и load.
 * Сами файл не читают и не пишут — всё делегируют {@link LabService}.
 */
public class StorageCommands {

    private final ConsoleIO io;
    private final LabService labService;

    public StorageCommands(ConsoleIO io, LabService labService) {
        this.io = io;
        this.labService = labService;
    }

    public void runSave(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException("Укажите путь к файлу: save <path>");
        }
        Path path = Paths.get(parts[1]);
        labService.saveToFile(path);
        io.println("OK данные сохранены в файл: " + path);
    }

    public void runLoad(String[] parts) {
        if (parts.length < 2) {
            throw new IllegalArgumentException("Укажите путь к файлу: load <path>");
        }
        Path path = Paths.get(parts[1]);
        labService.loadFromFile(path);
        io.println("OK данные загружены из файла: " + path);
    }
}
