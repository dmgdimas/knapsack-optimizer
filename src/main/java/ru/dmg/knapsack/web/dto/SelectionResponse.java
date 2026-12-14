package ru.dmg.knapsack.web.dto;

public record SelectionResponse(
        String name,
        long count,
        String weightKg,
        long value,
        String totalWeightKg,
        long totalValue
) {
}