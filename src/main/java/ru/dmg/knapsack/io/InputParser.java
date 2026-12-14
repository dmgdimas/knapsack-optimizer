package ru.dmg.knapsack.io;

import ru.dmg.knapsack.model.Item;
import ru.dmg.knapsack.model.KnapsackInput;
import ru.dmg.knapsack.model.KnapsackMode;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class InputParser {

    private InputParser() {
    }

    private record RawItem(
            String name,
            BigDecimal weightKg,
            long value,
            Integer maxCount,
            int lineNo
    ) {
    }

    public static KnapsackInput parse(Path path) throws IOException {
        BigDecimal capacityKg = null;
        KnapsackMode mode = KnapsackMode.ZERO_ONE;
        List<RawItem> rawItems = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;

            while ((line = reader.readLine()) != null) {
                lineNo++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                if (line.contains("=")) {
                    String[] parts = line.split("=", 2);
                    String key = parts[0].trim();
                    String value = parts[1].trim();

                    switch (key) {
                        case "capacityKg" -> capacityKg = parseDecimal(value, lineNo, "capacityKg");
                        case "mode" -> mode = parseMode(value, lineNo);
                        default -> throw error(lineNo, "Неизвестный параметр: " + key);
                    }
                } else {
                    rawItems.add(parseItem(line, lineNo));
                }
            }
        }

        if (capacityKg == null) {
            throw new IllegalArgumentException("В файле не задан capacityKg");
        }
        if (capacityKg.signum() < 0) {
            throw new IllegalArgumentException("capacityKg не может быть отрицательным");
        }

        if (mode == KnapsackMode.BOUNDED) {
            for (RawItem raw : rawItems) {
                if (raw.maxCount() == null) {
                    throw error(
                            raw.lineNo(),
                            "Для режима bounded укажите количество 4-м полем: "
                                    + "Название;Вес_в_кг;Полезность;Количество"
                    );
                }
            }
        }

        int scale = commonScale(capacityKg, rawItems);
        BigDecimal multiplier = BigDecimal.TEN.pow(scale);

        long capacity = toUnits(capacityKg, multiplier, "capacityKg");

        List<Item> items = new ArrayList<>(rawItems.size());
        for (RawItem raw : rawItems) {
            long weight = toUnits(
                    raw.weightKg(),
                    multiplier,
                    "вес предмета '" + raw.name() + "'"
            );

            int maxCount = mode == KnapsackMode.BOUNDED ? raw.maxCount() : 1;

            items.add(new Item(raw.name(), weight, raw.value(), maxCount));
        }

        return new KnapsackInput(capacity, scale, mode, items);
    }

    private static RawItem parseItem(String line, int lineNo) {
        String[] parts = line.split(";", 4);
        if (parts.length < 3) {
            throw error(lineNo, "Ожидался формат: Название;Вес_в_кг;Полезность[;Количество]");
        }

        String name = parts[0].trim();
        BigDecimal weightKg = parseDecimal(parts[1].trim(), lineNo, "вес");

        if (weightKg.signum() < 0) {
            throw error(lineNo, "Вес не может быть отрицательным");
        }

        long value;
        try {
            value = Long.parseLong(parts[2].trim());
        } catch (NumberFormatException e) {
            throw error(lineNo, "Полезность должна быть целым числом");
        }

        if (value < 0) {
            throw error(lineNo, "Полезность не может быть отрицательной");
        }

        Integer maxCount = null;
        if (parts.length == 4 && !parts[3].trim().isEmpty()) {
            try {
                maxCount = Integer.parseInt(parts[3].trim());
            } catch (NumberFormatException e) {
                throw error(lineNo, "Количество должно быть целым числом");
            }

            if (maxCount < 0) {
                throw error(lineNo, "Количество не может быть отрицательным");
            }
        }

        return new RawItem(name, weightKg, value, maxCount, lineNo);
    }

    private static BigDecimal parseDecimal(String text, int lineNo, String field) {
        try {
            return new BigDecimal(text.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw error(lineNo, field + ": ожидалось число, получено '" + text + "'");
        }
    }

    private static KnapsackMode parseMode(String text, int lineNo) {
        String normalized = text.trim().toUpperCase(Locale.ROOT).replace('-', '_');

        return switch (normalized) {
            case "0/1", "01", "0_1", "ZERO_ONE" -> KnapsackMode.ZERO_ONE;
            case "BOUNDED", "B" -> KnapsackMode.BOUNDED;
            case "UNBOUNDED", "U" -> KnapsackMode.UNBOUNDED;
            default -> throw error(lineNo, "Неизвестный режим: " + text);
        };
    }

    private static int commonScale(BigDecimal capacityKg, List<RawItem> items) {
        int scale = Math.max(0, capacityKg.scale());

        for (RawItem item : items) {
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

    private static IllegalArgumentException error(int lineNo, String message) {
        return new IllegalArgumentException("Строка " + lineNo + ": " + message);
    }
}