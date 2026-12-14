package ru.dmg.knapsack.model;

import java.util.List;

// capacity и веса хранятся в целых единицах
// scale означает: 1 кг = 10^scale единиц
public record KnapsackInput(
        long capacity,
        int scale,
        KnapsackMode mode,
        List<Item> items
) {
    public KnapsackInput {
        if (capacity < 0) {
            throw new IllegalArgumentException("Вместимость рюкзака не может быть отрицательной");
        }
        if (scale < 0) {
            throw new IllegalArgumentException("Масштаб не может быть отрицательным");
        }
        if (mode == null) {
            throw new IllegalArgumentException("Режим задачи не задан");
        }

        items = items == null ? List.of() : List.copyOf(items);
    }
}
