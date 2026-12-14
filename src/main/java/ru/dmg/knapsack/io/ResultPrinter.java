package ru.dmg.knapsack.io;

import ru.dmg.knapsack.model.Item;
import ru.dmg.knapsack.model.KnapsackInput;
import ru.dmg.knapsack.model.KnapsackResult;
import ru.dmg.knapsack.model.Selection;

import java.math.BigDecimal;

public final class ResultPrinter {

    private ResultPrinter() {
    }

    public static void print(KnapsackInput input, KnapsackResult result) {
        long freeCapacity = input.capacity() - result.totalWeight();

        System.out.println("Результат:");
        System.out.println("Режим: " + input.mode());
        System.out.println("Максимальная полезность: " + result.totalValue());
        System.out.println("Общий вес: "
                + formatKg(result.totalWeight(), input.scale())
                + " кг (" + result.totalWeight() + " ед.)");
        System.out.println("Вместимость: "
                + formatKg(input.capacity(), input.scale())
                + " кг (" + input.capacity() + " ед.)");
        System.out.println("Свободно: "
                + formatKg(freeCapacity, input.scale())
                + " кг (" + freeCapacity + " ед.)");
        System.out.println("Выбрано типов: "
                + result.selections().size()
                + " из " + input.items().size());
        System.out.println("Всего предметов: " + result.totalItemCount());

        System.out.println();

        if (result.selections().isEmpty()) {
            System.out.println("Ни один предмет не выбран.");
            return;
        }

        System.out.println("Выбранные предметы:");

        int index = 1;
        for (Selection selection : result.selections()) {
            Item item = selection.item();

            System.out.printf(
                    "%2d. %-30s x%d, вес/шт=%s кг, полезность/шт=%d%n",
                    index++,
                    item.name(),
                    selection.count(),
                    formatKg(item.weight(), input.scale()),
                    item.value()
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