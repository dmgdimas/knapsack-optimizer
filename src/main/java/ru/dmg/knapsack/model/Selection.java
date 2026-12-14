package ru.dmg.knapsack.model;

public record Selection(Item item, long count) {

    public Selection {
        if (item == null) {
            throw new IllegalArgumentException("Предмет не может быть null");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }
    }
}