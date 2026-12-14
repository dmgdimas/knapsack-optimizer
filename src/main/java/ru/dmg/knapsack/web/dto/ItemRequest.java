package ru.dmg.knapsack.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ItemRequest(
        @NotBlank String name,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal weightKg,

        @NotNull
        @Min(0)
        Long value,

        @Min(0)
        Integer maxCount
) {
}