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
        for (Map.Entry<Class<? extends MediaProgress>, ProgressCalculator<?>> e : calculators.entrySet()) {
            if (e.getKey().isInstance(progress)) {
                return ((ProgressCalculator<MediaProgress>) e.getValue()).calculate(progress);
            }
        }

        throw new IllegalArgumentException(
                "Calculator not found for progress type: " + progress.getClass().getSimpleName()
        );
    }

}