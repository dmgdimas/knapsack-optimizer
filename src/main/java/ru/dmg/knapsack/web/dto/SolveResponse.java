package ru.dmg.knapsack.web.dto;

import ru.dmg.knapsack.model.KnapsackMode;

import java.util.List;

public record SolveResponse(
        KnapsackMode mode,
        long totalValue,
        String totalWeightKg,
        String capacityKg,
        String freeWeightKg,
        int selectedTypes,
        long totalItemCount,
        List<SelectionResponse> selections
) {
}