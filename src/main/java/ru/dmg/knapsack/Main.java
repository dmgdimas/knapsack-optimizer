package ru.dmg.knapsack;

import ru.dmg.knapsack.io.InputParser;
import ru.dmg.knapsack.model.Item;
import ru.dmg.knapsack.model.KnapsackInput;
import ru.dmg.knapsack.model.KnapsackMode;

import java.math.BigDecimal;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Использование: Main <путь_к_файлу_с_данными>");
            System.exit(1);
        }

        try {
            KnapsackInput input = InputParser.parse(Path.of(args[0]));
            printInput(input);
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(2);
        }
    }

    private static void printInput(KnapsackInput input) {
        System.out.println("Режим: " + input.mode());
        System.out.println("Вместимость: "
                + formatKg(input.capacity(), input.scale())
                + " кг (" + input.capacity() + " ед.)");
        System.out.println("Масштаб: 1 кг = 10^" + input.scale() + " единиц");
        System.out.println("Предметов: " + input.items().size());

        for (int i = 0; i < input.items().size(); i++) {
            Item item = input.items().get(i);

            System.out.printf(
                    "%2d. %-30s вес=%s кг (%d ед.), полезность=%d%n",
                    i + 1,
                    item.name(),
                    formatKg(item.weight(), input.scale()),
                    item.weight(),
                    item.value()
            );
        }

        if (input.mode() != KnapsackMode.ZERO_ONE) {
            System.out.println();
            System.out.println("Пока решатель будет поддерживать только 0/1. Другие режимы добавим позже.");
        }
    }

    private static String formatKg(long units, int scale) {
        return BigDecimal.valueOf(units)
                .movePointLeft(scale)
                .stripTrailingZeros()
                .toPlainString();
    }
}