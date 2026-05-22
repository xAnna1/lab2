package ru.javalaboratory1.lab.cli;

import ru.javalaboratory1.lab.cli.commands.BatchCommands;
import ru.javalaboratory1.lab.cli.commands.MoveCommands;
import ru.javalaboratory1.lab.cli.commands.ReagentCommands;
import ru.javalaboratory1.lab.cli.commands.ReportCommands;
import ru.javalaboratory1.lab.cli.commands.StorageCommands;
import ru.javalaboratory1.lab.service.LabService;
import ru.javalaboratory1.lab.service.ReagentBatchService;
import ru.javalaboratory1.lab.service.ReagentService;
import ru.javalaboratory1.lab.service.StockMoveService;
import ru.javalaboratory1.lab.storage.FileLoadException;

public class CommandRunner {

    private final ConsoleIO io;
    private final ReagentCommands reagentCommands;
    private final BatchCommands batchCommands;
    private final MoveCommands moveCommands;
    private final ReportCommands reportCommands;
    private final StorageCommands storageCommands;

    public CommandRunner(ConsoleIO io, ReagentService reagentService,
                         ReagentBatchService batchService, StockMoveService moveService,
                         LabService labService) {
        this.io = io;
        this.reagentCommands = new ReagentCommands(io, reagentService);
        this.batchCommands = new BatchCommands(io, reagentService, batchService);
        this.moveCommands = new MoveCommands(io, moveService);
        this.reportCommands = new ReportCommands(io, reagentService, batchService);
        this.storageCommands = new StorageCommands(io, labService);
    }

    public void run() {
        io.println("Система учёта реактивов. Введите 'help' для справки.");
        while (true) {
            String line = io.readLine("> ");
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+");
            String command = parts[0];
            try {
                switch (command) {
                    case "reag_add"      -> reagentCommands.runReagAdd();
                    case "reag_list"     -> reagentCommands.runReagList(parts);
                    case "batch_add"     -> batchCommands.runBatchAdd(parts);
                    case "batch_list"    -> batchCommands.runBatchList(parts);
                    case "batch_show"    -> batchCommands.runBatchShow(parts);
                    case "move_add"      -> moveCommands.runMoveAdd(parts);
                    case "move_list"     -> moveCommands.runMoveList(parts);
                    case "batch_update"  -> batchCommands.runBatchUpdate(parts);
                    case "batch_archive" -> batchCommands.runBatchArchive(parts);
                    case "stock_report"  -> reportCommands.runStockReport(parts);
                    case "save"          -> storageCommands.runSave(parts);
                    case "load"          -> storageCommands.runLoad(parts);
                    case "help"          -> printHelp();
                    case "exit"          -> {
                        io.println("До свидания!");
                        return;
                    }
                    default -> io.println(
                            "Неизвестная команда: '" + command + "'. Введите 'help' для справки.");
                }
            } catch (FileLoadException e) {
                io.println(e.getMessage());
            } catch (IllegalArgumentException e) {
                io.println("Ошибка: " + e.getMessage());
            } catch (Exception e) {
                io.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void printHelp() {
        io.println("Доступные команды:");
        io.println("  reag_add                              — создать реактив");
        io.println("  reag_list [--q TEXT]                  — список реактивов (поиск по подстроке)");
        io.println("  batch_add <reagent_id>                — создать партию");
        io.println("  batch_list <reagent_id> [--active]    — партии реактива");
        io.println("  batch_show <batch_id>                 — карточка партии");
        io.println("  move_add <batch_id>                   — добавить движение (IN/OUT/DISCARD)");
        io.println("  move_list <batch_id> [--last N]       — история движений");
        io.println("  batch_update <batch_id> field=value   — обновить поля партии");
        io.println("                                          поля: location, label, expiresAt, status");
        io.println("  batch_archive <batch_id>              — архивировать партию");
        io.println("  stock_report [--expires-before DATE]  — отчёт о просрочке (DATE: YYYY-MM-DD)");
        io.println("  save <path>                           — сохранить все данные в XML-файл");
        io.println("  load <path>                           — загрузить данные из XML-файла");
        io.println("  help                                  — эта справка");
        io.println("  exit                                  — выход");
    }
}
