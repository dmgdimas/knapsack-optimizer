package ru.dmg.knapsack.model;

public record Item(String name, long weight, long value) {
    public Item {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Название не может быть пустым");
        if (weight < 0) throw new IllegalArgumentException("Вес не может быть отрицательным");
        if (value < 0) throw new IllegalArgumentException("Полезность не может быть отрицательной");
        name = name.strip();
    }
}
