package ru.javalaboratory1.lab.storage;

import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.domain.StockMove;

import java.util.ArrayList;
import java.util.List;

/**
 * Снимок всех данных программы: три коллекции в одном объекте.
 * Используется как промежуточный контейнер между памятью и XML-файлом.
 */
public class LabData {

    private List<Reagent> reagents = new ArrayList<>();
    private List<ReagentBatch> batches = new ArrayList<>();
    private List<StockMove> moves = new ArrayList<>();

    public List<Reagent> getReagents() { return reagents; }
    public void setReagents(List<Reagent> reagents) { this.reagents = reagents; }

    public List<ReagentBatch> getBatches() { return batches; }
    public void setBatches(List<ReagentBatch> batches) { this.batches = batches; }

    public List<StockMove> getMoves() { return moves; }
    public void setMoves(List<StockMove> moves) { this.moves = moves; }
}
