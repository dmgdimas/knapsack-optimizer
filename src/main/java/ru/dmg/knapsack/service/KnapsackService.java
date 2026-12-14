package ru.dmg.knapsack.service;

import org.springframework.stereotype.Service;
import ru.dmg.knapsack.model.Item;
import ru.dmg.knapsack.model.KnapsackInput;
import ru.dmg.knapsack.model.KnapsackMode;
import ru.dmg.knapsack.model.KnapsackResult;
import ru.dmg.knapsack.model.Selection;
import ru.dmg.knapsack.solver.KnapsackSolver;
import ru.dmg.knapsack.web.dto.ItemRequest;
import ru.dmg.knapsack.web.dto.SelectionResponse;
import ru.dmg.knapsack.web.dto.SolveRequest;
import ru.dmg.knapsack.web.dto.SolveResponse;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class KnapsackService {

    public SolveResponse solve(SolveRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Пустой запрос");
        }
        if (request.mode() == null) {
            throw new IllegalArgumentException("Не указан режим задачи");
        }
        if (request.capacityKg() == null) {
            throw new IllegalArgumentException("Не указана вместимость рюкзака");
        }
        if (request.capacityKg().signum() < 0) {
            throw new IllegalArgumentException("Вместимость не может быть отрицательной");
        }

        List<ItemRequest> rawItems = request.items() == null ? List.of() : request.items();

        for (ItemRequest raw : rawItems) {
            if (raw == null) {
                throw new IllegalArgumentException("Предмет не может быть null");
            }
            if (raw.name() == null || raw.name().isBlank()) {
                throw new IllegalArgumentException("Название предмета не может быть пустым");
            }
            if (raw.weightKg() == null) {
                throw new IllegalArgumentException("Не указан вес предмета: " + raw.name());
            }
            if (raw.weightKg().signum() < 0) {
                throw new IllegalArgumentException("Вес не может быть отрицательным: " + raw.name());
            }
            if (raw.value() == null) {
                throw new IllegalArgumentException("Не указана полезность предмета: " + raw.name());
            }
            if (raw.value() < 0) {
                throw new IllegalArgumentException("Полезность не может быть отрицательной: " + raw.name());
            }

            if (request.mode() == KnapsackMode.BOUNDED) {
                if (raw.maxCount() == null) {
                    throw new IllegalArgumentException(
                            "Для ограниченного рюкзака укажите maxCount для предмета: " + raw.name()
                    );
                }
                if (raw.maxCount() < 0) {
                    throw new IllegalArgumentException(
                            "maxCount не может быть отрицательным: " + raw.name()
                    );
                }
            }
        }

        int scale = commonScale(request.capacityKg(), rawItems);
        BigDecimal multiplier = BigDecimal.TEN.pow(scale);

        long capacity = toUnits(request.capacityKg(), multiplier, "capacityKg");

        List<Item> items = new ArrayList<>();
        for (ItemRequest raw : rawItems) {
            long weight = toUnits(raw.weightKg(), multiplier, "вес предмета '" + raw.name() + "'");
            int maxCount = request.mode() == KnapsackMode.BOUNDED ? raw.maxCount() : 1;

            items.add(new Item(raw.name(), weight, raw.value(), maxCount));
        }

        KnapsackInput input = new KnapsackInput(capacity, scale, request.mode(), items);
        KnapsackResult result = KnapsackSolver.solve(input);

        return toResponse(input, result);
    }

    private SolveResponse toResponse(KnapsackInput input, KnapsackResult result) {
        long freeCapacity = input.capacity() - result.totalWeight();

        List<SelectionResponse> selections = new ArrayList<>();
        for (Selection selection : result.selections()) {
            Item item = selection.item();

            long totalWeight = Math.multiplyExact(item.weight(), selection.count());
            long totalValue = Math.multiplyExact(item.value(), selection.count());

            selections.add(new SelectionResponse(
                    item.name(),
                    selection.count(),
                    formatKg(item.weight(), input.scale()),
                    item.value(),
                    formatKg(totalWeight, input.scale()),
                    totalValue
            ));
        }

        return new SolveResponse(
                input.mode(),
                result.totalValue(),
                formatKg(result.totalWeight(), input.scale()),
                formatKg(input.capacity(), input.scale()),
                formatKg(freeCapacity, input.scale()),
                result.selections().size(),
                result.totalItemCount(),
                selections
        );
    }

    private static int commonScale(BigDecimal capacityKg, List<ItemRequest> items) {
        int scale = Math.max(0, capacityKg.scale());

        for (ItemRequest item : items) {
            scale = Math.max(scale, Math.max(0, item.weightKg().scale()));
        }

        return scale;
    }

    private static long toUnits(BigDecimal kg, BigDecimal multiplier, String field) {
        try {
            return kg.multiply(multiplier).longValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    field + ": не удалось перевести в целые единицы: " + kg,
                    e
            );
        }
    }

    private static String formatKg(long units, int scale) {
        return BigDecimal.valueOf(units)
                .movePointLeft(scale)
                .stripTrailingZeros()
                .toPlainString();
    }
}