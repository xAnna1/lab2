package ru.javalaboratory1.lab.cli.commands;

import ru.javalaboratory1.lab.cli.ConsoleIO;
import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.service.ReagentService;

import java.util.List;

public class ReagentCommands {

    private final ConsoleIO io;
    private final ReagentService reagentService;

    public ReagentCommands(ConsoleIO io, ReagentService reagentService) {
        this.io = io;
        this.reagentService = reagentService;
    }

    public void runReagAdd() {
        String name = io.readNonEmpty("Название: ");
        String formula = io.readLine("Формула: ");
        String cas = io.readLine("CAS (можно пусто): ");
        String hazardClass = io.readLine("Класс опасности (можно пусто): ");

        Reagent reagent = new Reagent();
        reagent.setName(name);
        reagent.setFormula(formula.isEmpty() ? null : formula);
        reagent.setCas(cas.isEmpty() ? null : cas);
        reagent.setHazardClass(hazardClass.isEmpty() ? null : hazardClass);

        long id = reagentService.add(reagent);
        io.println("OK reagent_id=" + id);
    }

    public void runReagList(String[] parts) {
        String query = null;
        for (int i = 1; i < parts.length - 1; i++) {
            if ("--q".equals(parts[i])) {
                query = parts[i + 1];
            }
        }
        List<Reagent> list = reagentService.list(query);
        if (list.isEmpty()) {
            io.println("Реактивы не найдены.");
            return;
        }
        for (Reagent r : list) {
            String formula = (r.getFormula() != null) ? r.getFormula() : "";
            io.println("#" + r.getId() + " " + r.getName() + " (" + formula + ")");
        }
    }
}
