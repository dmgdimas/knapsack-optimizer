package ru.dmg.knapsack.solver;

import ru.dmg.knapsack.model.Item;
import ru.dmg.knapsack.model.KnapsackInput;
import ru.dmg.knapsack.model.KnapsackResult;
import ru.dmg.knapsack.model.Selection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;

public final class KnapsackSolver {

    private KnapsackSolver() {
    }

    public static KnapsackResult solve(KnapsackInput input) {
        return switch (input.mode()) {
            case ZERO_ONE -> solveZeroOne(input);
            case UNBOUNDED -> solveUnbounded(input);
            case BOUNDED -> solveBounded(input);
        };
    }

    private static int capacityAsInt(KnapsackInput input) {
        if (input.capacity() > Integer.MAX_VALUE - 1L) {
            throw new IllegalArgumentException(
                    "Вместимость слишком велика для табличного DP: " + input.capacity()
            );
        }
        return (int) input.capacity();
    }

    // 0/1 рюкзак

    private static KnapsackResult solveZeroOne(KnapsackInput input) {
        int capacity = capacityAsInt(input);
        List<Item> items = input.items();

        long[] weights = new long[items.size()];
        long[] values = new long[items.size()];

        for (int i = 0; i < items.size(); i++) {
            weights[i] = items.get(i).weight();
            values[i] = items.get(i).value();
        }

        List<Integer> selectedIndices = zeroOneDp(weights, values, capacity);

        List<Selection> selections = new ArrayList<>();
        for (int index : selectedIndices) {
            selections.add(new Selection(items.get(index), 1));
        }

        return KnapsackResult.fromSelections(selections);
    }


    private static List<Integer> zeroOneDp(long[] weights, long[] values, int capacity) {
        int n = weights.length;

        long[] dp = new long[capacity + 1];
        BitSet[] take = new BitSet[n];

        for (int i = 0; i < n; i++) {
            BitSet row = new BitSet(capacity + 1);
            take[i] = row;

            if (weights[i] > capacity) {
                continue;
            }

            int weight = (int) weights[i];
            long value = values[i];

            // Справа налево, чтобы каждый элемент брался не более одного раза.
            for (int j = capacity; j >= weight; j--) {
                long candidate = dp[j - weight] + value;

                if (candidate > dp[j]) {
                    dp[j] = candidate;
                    row.set(j);
                }
            }
        }

        List<Integer> selected = new ArrayList<>();
        int remainingCapacity = capacity;

        for (int i = n - 1; i >= 0; i--) {
            if (take[i].get(remainingCapacity)) {
                selected.add(i);
                remainingCapacity -= (int) weights[i];
            }
        }

        Collections.reverse(selected);
        return selected;
    }

    // Неограниченный рюкзак

    private static KnapsackResult solveUnbounded(KnapsackInput input) {
        int capacity = capacityAsInt(input);
        List<Item> items = input.items();
        int n = items.size();

        for (Item item : items) {
            if (item.weight() == 0 && item.value() > 0) {
                throw new IllegalArgumentException(
                        "Неограниченная полезность: предмет '" + item.name()
                                + "' имеет нулевой вес и положительную полезность"
                );
            }
        }

        long[] dp = new long[capacity + 1];
        int[] lastItem = new int[capacity + 1];
        Arrays.fill(lastItem, -1);

        for (int j = 1; j <= capacity; j++) {
            for (int i = 0; i < n; i++) {
                Item item = items.get(i);

                if (item.weight() <= 0 || item.weight() > j) {
                    continue;
                }

                int weight = (int) item.weight();
                long candidate = dp[j - weight] + item.value();

                if (candidate > dp[j]) {
                    dp[j] = candidate;
                    lastItem[j] = i;
                }
            }
        }

        long[] counts = new long[n];
        int remainingCapacity = capacity;

        while (remainingCapacity > 0 && lastItem[remainingCapacity] >= 0) {
            int itemIndex = lastItem[remainingCapacity];
            counts[itemIndex]++;
            remainingCapacity -= (int) items.get(itemIndex).weight();
        }

        List<Selection> selections = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (counts[i] > 0) {
                selections.add(new Selection(items.get(i), counts[i]));
            }
        }

        return KnapsackResult.fromSelections(selections);
    }

    // Ограниченный рюкзак

    private record Bundle(int originalIndex, long weight, long value, int count) {
    }


    private static KnapsackResult solveBounded(KnapsackInput input) {
        int capacity = capacityAsInt(input);
        List<Item> items = input.items();

        List<Bundle> bundles = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);

            int count = item.maxCount();
            if (count <= 0 || item.value() == 0) {
                continue;
            }

            if (item.weight() > 0) {
                long maxByCapacity = capacity / item.weight();
                count = (int) Math.min((long) count, maxByCapacity);
            }

            long power = 1;
            while (count > 0) {
                int take = (int) Math.min(power, count);

                long bundleWeight = Math.multiplyExact(item.weight(), take);
                long bundleValue = Math.multiplyExact(item.value(), take);

                bundles.add(new Bundle(i, bundleWeight, bundleValue, take));

                count -= take;
                power <<= 1;
            }
        }

        long[] weights = new long[bundles.size()];
        long[] values = new long[bundles.size()];

        for (int i = 0; i < bundles.size(); i++) {
            weights[i] = bundles.get(i).weight();
            values[i] = bundles.get(i).value();
        }

        List<Integer> selectedBundleIndices = zeroOneDp(weights, values, capacity);

        long[] counts = new long[items.size()];
        for (int bundleIndex : selectedBundleIndices) {
            Bundle bundle = bundles.get(bundleIndex);
            counts[bundle.originalIndex()] += bundle.count();
        }

        List<Selection> selections = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (counts[i] > 0) {
                selections.add(new Selection(items.get(i), counts[i]));
            }
        }

        return KnapsackResult.fromSelections(selections);
    }
}