package ru.javalaboratory1.lab;

import javafx.application.Application;
import ru.javalaboratory1.lab.cli.CommandRunner;
import ru.javalaboratory1.lab.cli.ConsoleIO;
import ru.javalaboratory1.lab.service.LabService;
import ru.javalaboratory1.lab.service.ReagentBatchService;
import ru.javalaboratory1.lab.service.ReagentService;
import ru.javalaboratory1.lab.service.StockMoveService;
import ru.javalaboratory1.lab.storage.FileLoadException;
import ru.javalaboratory1.lab.ui.MainApp;

import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Точка входа.
 *
 * Запуск без аргументов или с путём к файлу — графический интерфейс (JavaFX).
 * Запуск с первым аргументом "cli" — консольный интерфейс (CLI из ЛР1).
 *
 * Необязательный путь к XML-файлу можно указать аргументом командной строки:
 *   - в режиме UI:  первый аргумент;
 *   - в режиме CLI: второй аргумент (после "cli").
 * Указанный файл загружается в память сразу при запуске.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("cli")) {
            runCli(Arrays.copyOfRange(args, 1, args.length));
        } else {
            // В UI args передаются в MainApp как параметры приложения.
            Application.launch(MainApp.class, args);
        }
    }

    private static void runCli(String[] args) {
        ReagentService reagentService = new ReagentService();
        ReagentBatchService batchService = new ReagentBatchService(reagentService);
        StockMoveService moveService = new StockMoveService(batchService);
        LabService labService = new LabService(reagentService, batchService, moveService);
        ConsoleIO io = new ConsoleIO(new Scanner(System.in));

        if (args.length > 0) {
            String path = args[0];
            try {
                labService.loadFromFile(Paths.get(path));
                io.println("Данные загружены из файла: " + path);
            } catch (FileLoadException e) {
                io.println(e.getMessage());
                io.println("Программа запущена с пустыми данными.");
            }
        }

        CommandRunner runner =
                new CommandRunner(io, reagentService, batchService, moveService, labService);
        runner.run();
    }
}
