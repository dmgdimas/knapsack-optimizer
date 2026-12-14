package ru.dmg.knapsack.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import ru.dmg.knapsack.model.KnapsackMode;

import java.math.BigDecimal;
import java.util.List;

public record SolveRequest(
        @NotNull
        @DecimalMin("0.0")
        BigDecimal capacityKg,

        @NotNull
        KnapsackMode mode,

        @NotNull
        List<@Valid ItemRequest> items
) {
}