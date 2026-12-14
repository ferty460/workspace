package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.progress.WatchProgress;
import org.springframework.stereotype.Component;

@Component
public class WatchProgressCalculator implements ProgressCalculator<WatchProgress> {

    @Override
    public double calculate(WatchProgress progress) {
        Integer watched = progress.getWatchedEpisodes();
        Integer total = progress.getTotalEpisodes();

        if (watched == null || total == null || total == 0) {
            return 0;
        }

        return Math.min(1.0, (double) watched / total);
    }

    @Override
    public Class<WatchProgress> getSupportedType() {
        return WatchProgress.class;
    }

}