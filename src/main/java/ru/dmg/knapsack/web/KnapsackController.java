package ru.dmg.knapsack.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.dmg.knapsack.service.KnapsackService;
import ru.dmg.knapsack.web.dto.SolveRequest;
import ru.dmg.knapsack.web.dto.SolveResponse;

@RestController
@RequestMapping("/api")
public class KnapsackController {

    private final KnapsackService service;

    public KnapsackController(KnapsackService service) {
        this.service = service;
    }

    @PostMapping("/solve")
    public SolveResponse solve(@Valid @RequestBody SolveRequest request) {
        return service.solve(request);
    }
}