package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.progress.BookProgress;
import com.example.workspace.media_library.model.progress.WatchProgress;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("ProgressCalculatorRegistry")
class ProgressCalculatorRegistryTest {

    @Test
    @DisplayName("calculates percentage for BookProgress")
    void calculatesForBookProgress() {
        BookProgressCalculator bookCalc = mock(BookProgressCalculator.class);
        when(bookCalc.getSupportedType()).thenReturn(BookProgress.class);
        when(bookCalc.calculate(any(BookProgress.class))).thenReturn(0.75);

        ProgressCalculatorRegistry registry = new ProgressCalculatorRegistry(List.of(bookCalc));

        BookProgress progress = new BookProgress();
        double result = registry.calculatePercent(progress);

        assertThat(result).isEqualTo(0.75);
    }

    @Test
    @DisplayName("calculates percentage for WatchProgress")
    void calculatesForWatchProgress() {
        WatchProgressCalculator watchCalc = mock(WatchProgressCalculator.class);
        when(watchCalc.getSupportedType()).thenReturn(WatchProgress.class);
        when(watchCalc.calculate(any(WatchProgress.class))).thenReturn(0.5);

        ProgressCalculatorRegistry registry = new ProgressCalculatorRegistry(List.of(watchCalc));

        WatchProgress progress = new WatchProgress();
        double result = registry.calculatePercent(progress);

        assertThat(result).isEqualTo(0.5);
    }

    @Test
    @DisplayName("selects correct calculator for multiple types")
    void selectsCorrectCalculator() {
        BookProgressCalculator bookCalc = mock(BookProgressCalculator.class);
        when(bookCalc.getSupportedType()).thenReturn(BookProgress.class);
        when(bookCalc.calculate(any(BookProgress.class))).thenReturn(0.8);

        WatchProgressCalculator watchCalc = mock(WatchProgressCalculator.class);
        when(watchCalc.getSupportedType()).thenReturn(WatchProgress.class);
        when(watchCalc.calculate(any(WatchProgress.class))).thenReturn(0.6);

        ProgressCalculatorRegistry registry = new ProgressCalculatorRegistry(List.of(bookCalc, watchCalc));

        BookProgress bookProgress = new BookProgress();
        WatchProgress watchProgress = new WatchProgress();

        assertThat(registry.calculatePercent(bookProgress)).isEqualTo(0.8);
        assertThat(registry.calculatePercent(watchProgress)).isEqualTo(0.6);
    }

    @Test
    @DisplayName("throws IllegalArgumentException when calculator not found")
    void throwsWhenCalculatorNotFound() {
        ProgressCalculatorRegistry registry = new ProgressCalculatorRegistry(List.of());

        BookProgress progress = new BookProgress();

        assertThatThrownBy(() -> registry.calculatePercent(progress))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Calculator not found for progress type");
    }

}