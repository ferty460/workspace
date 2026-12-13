package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.progress.MediaProgress;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ProgressCalculatorRegistry {

    private final Map<Class<? extends MediaProgress>, ProgressCalculator<?>> calculators;

    public ProgressCalculatorRegistry(List<ProgressCalculator<?>> calculatorList) {
        this.calculators = calculatorList.stream()
                .collect(Collectors.toMap(ProgressCalculator::getSupportedType, Function.identity()));
    }

    @SuppressWarnings("unchecked")
    public double calculatePercent(MediaProgress progress) {
        ProgressCalculator<MediaProgress> calculator =
                (ProgressCalculator<MediaProgress>) calculators.get(progress.getClass());

        if (calculator == null) {
            throw new IllegalArgumentException("Calculator not found for progress type: " +
                    progress.getClass().getSimpleName());
        }

        return calculator.calculate(progress);
    }

}