package ru.dmg.knapsack.model;

public record Item(String name, long weight, long value, int maxCount) {
    public Item {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Название не может быть пустым");
        if (weight < 0) throw new IllegalArgumentException("Вес не может быть отрицательным");
        if (value < 0) throw new IllegalArgumentException("Полезность не может быть отрицательной");
        if (maxCount < 0) throw new IllegalArgumentException("Максимальное количество не может быть отрицательным: " + name);
        name = name.strip();
    }

    public Item(String name, long weight, long value) {
        this(name, weight, value, 1);
    }
}
