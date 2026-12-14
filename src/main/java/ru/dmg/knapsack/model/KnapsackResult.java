package ru.dmg.knapsack.model;

import java.util.List;


// totalWeight хранится в тех же целых единицах, что и веса предметов.
// selections содержит выбранные предметы и их количество.

public record KnapsackResult(
        long totalValue,
        long totalWeight,
        List<Selection> selections
) {

    public KnapsackResult {
        if (totalValue < 0) {
            throw new IllegalArgumentException("Суммарная полезность не может быть отрицательной");
        }
        if (totalWeight < 0) {
            throw new IllegalArgumentException("Суммарный вес не может быть отрицательным");
        }

        selections = selections == null ? List.of() : List.copyOf(selections);
    }

    public static KnapsackResult fromSelections(List<Selection> selections) {
        List<Selection> safeSelections = selections == null ? List.of() : selections;

        long totalValue = 0;
        long totalWeight = 0;

        for (Selection selection : safeSelections) {
            long itemValue = Math.multiplyExact(selection.item().value(), selection.count());
            long itemWeight = Math.multiplyExact(selection.item().weight(), selection.count());

            totalValue = Math.addExact(totalValue, itemValue);
            totalWeight = Math.addExact(totalWeight, itemWeight);
        }

        return new KnapsackResult(totalValue, totalWeight, safeSelections);
    }

    public long totalItemCount() {
        long total = 0;
        for (Selection selection : selections) {
            total = Math.addExact(total, selection.count());
        }
        return total;
    }
}