package ru.dmg.knapsack;

import ru.dmg.knapsack.io.InputParser;
import ru.dmg.knapsack.io.ResultPrinter;
import ru.dmg.knapsack.model.KnapsackInput;
import ru.dmg.knapsack.model.KnapsackResult;
import ru.dmg.knapsack.solver.KnapsackSolver;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Использование: Main <путь_к_файлу_с_данными>");
            System.exit(1);
        }

        try {
            KnapsackInput input = InputParser.parse(Path.of(args[0]));
            KnapsackResult result = KnapsackSolver.solve(input);
            ResultPrinter.print(input, result);
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(2);
        }
    }
}