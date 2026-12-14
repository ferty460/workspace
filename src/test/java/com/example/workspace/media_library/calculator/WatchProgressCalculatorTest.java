package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.progress.WatchProgress;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("WatchProgressCalculator")
class WatchProgressCalculatorTest {

    private final WatchProgressCalculator calculator = new WatchProgressCalculator();

    private WatchProgress progress(Integer watched, Integer total) {
        WatchProgress p = new WatchProgress();
        p.setWatchedEpisodes(watched);
        p.setTotalEpisodes(total);

        return p;
    }

    @Test
    @DisplayName("returns 0 when totalEpisodes is null")
    void returns0WhenTotalNull() {
        WatchProgress p = progress(5, null);
        assertThat(calculator.calculate(p)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("returns 0 when totalEpisodes is 0")
    void returns0WhenTotalZero() {
        WatchProgress p = progress(5, 0);
        assertThat(calculator.calculate(p)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("returns 0 when watchedEpisodes is null")
    void returns0WhenWatchedNull() {
        WatchProgress p = progress(null, 20);
        assertThat(calculator.calculate(p)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("calculates correct percentage")
    void calculatesCorrectPercentage() {
        WatchProgress p = progress(10, 20);
        assertThat(calculator.calculate(p)).isEqualTo(0.5);
    }

    @Test
    @DisplayName("caps at 1.0 when watched exceeds total")
    void capsAt1() {
        WatchProgress p = progress(25, 20);
        assertThat(calculator.calculate(p)).isEqualTo(1.0);
    }

    @Test
    @DisplayName("returns WatchProgress class as supported type")
    void returnsSupportedType() {
        assertThat(calculator.getSupportedType()).isEqualTo(WatchProgress.class);
    }

}