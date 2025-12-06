package com.example.lab6;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class LottoResult {

    private final int runIndex;
    private final List<Integer> numbers;
    private final LocalDateTime generatedAt;

    public LottoResult(int runIndex, List<Integer> numbers, LocalDateTime generatedAt) {
        this.runIndex = runIndex;
        this.numbers = numbers;
        this.generatedAt = generatedAt;
    }

    public int getRunIndex() {
        return runIndex;
    }

    public List<Integer> getNumbers() {
        return numbers;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public String numbersAsString() {
        return numbers.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }
}
