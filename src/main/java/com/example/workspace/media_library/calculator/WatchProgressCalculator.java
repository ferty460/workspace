package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.progress.WatchProgress;
import org.springframework.stereotype.Component;

@Component
public class WatchProgressCalculator implements ProgressCalculator<WatchProgress> {

    @Override
    public double calculate(WatchProgress progress) {
        if (progress.getTotalSeasons() == null || progress.getTotalEpisodes() == null) {
            return 0;
        }
        int watched = ((progress.getCurrentSeason() - 1) * progress.getTotalEpisodes()) + progress.getCurrentEpisode();
        int total = progress.getTotalSeasons() * progress.getTotalEpisodes();
        return Math.min(1.0, (double) watched / total);
    }

    @Override
    public Class<WatchProgress> getSupportedType() {
        return WatchProgress.class;
    }

}