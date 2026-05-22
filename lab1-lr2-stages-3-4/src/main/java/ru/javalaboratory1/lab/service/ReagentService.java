package ru.javalaboratory1.lab.service;

import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.validation.ReagentValidator;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ReagentService {

    private final ArrayList<Reagent> reagents = new ArrayList<>();
    private long nextId = 1;

    public long add(Reagent reagent) {
        ReagentValidator.validate(reagent);
        Instant now = Instant.now();
        reagent.setId(nextId++);
        reagent.setOwnerUsername("SYSTEM");
        reagent.setCreatedAt(now);
        reagent.setUpdatedAt(now);
        reagents.add(reagent);
        return reagent.getId();
    }

    public Reagent getById(long id) {
        for (Reagent r : reagents) {
            if (r.getId() == id) {
                return r;
            }
        }
        throw new IllegalArgumentException("Реактив с id=" + id + " не найден");
    }

    public List<Reagent> list(String query) {
        if (query == null || query.isEmpty()) {
            return new ArrayList<>(reagents);
        }
        String lowerQuery = query.toLowerCase();
        List<Reagent> result = new ArrayList<>();
        for (Reagent r : reagents) {
            boolean matchName = r.getName().toLowerCase().contains(lowerQuery);
            boolean matchFormula = r.getFormula() != null
                    && r.getFormula().toLowerCase().contains(lowerQuery);
            boolean matchCas = r.getCas() != null
                    && r.getCas().toLowerCase().contains(lowerQuery);
            if (matchName || matchFormula || matchCas) {
                result.add(r);
            }
        }
        return result;
    }

    public void update(long id, String name, String formula, String cas, String hazardClass) {
        Reagent existing = getById(id);
        Reagent candidate = new Reagent();
        candidate.setName(name);
        candidate.setFormula(formula);
        candidate.setCas(cas);
        candidate.setHazardClass(hazardClass);
        ReagentValidator.validate(candidate);
        existing.setName(name);
        existing.setFormula(formula);
        existing.setCas(cas);
        existing.setHazardClass(hazardClass);
        existing.setUpdatedAt(Instant.now());
    }

    public void remove(long id) {
        Reagent reagent = getById(id);
        reagents.remove(reagent);
    }

    /** Все реактивы из памяти (копия списка) — для сохранения в файл. */
    public List<Reagent> listAll() {
        return new ArrayList<>(reagents);
    }

    /**
     * Полностью заменяет реактивы в памяти загруженными из файла.
     * Счётчик id сдвигается так, чтобы новые реактивы не конфликтовали с загруженными.
     */
    public void replaceAll(List<Reagent> loaded) {
        reagents.clear();
        reagents.addAll(loaded);
        long maxId = 0;
        for (Reagent reagent : reagents) {
            if (reagent.getId() > maxId) {
                maxId = reagent.getId();
            }
        }
        nextId = maxId + 1;
    }
}
