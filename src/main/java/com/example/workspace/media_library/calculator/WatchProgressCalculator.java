package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.media.WatchableMedia;
import com.example.workspace.media_library.model.progress.WatchProgress;
import org.springframework.stereotype.Component;

@Component
public class WatchProgressCalculator implements ProgressCalculator<WatchProgress> {

    @Override
    public double calculate(WatchProgress progress) {
        Media media = progress.getUserMedia().getMedia();

        if (!(media instanceof WatchableMedia watchable)) {
            return 0;
        }

        Integer totalSeasons = watchable.getSeasonCount();
        Integer totalEpisodes = watchable.getEpisodeCount();

        if (totalSeasons == null || totalEpisodes == null) {
            return 0;
        }

        int watched = ((progress.getCurrentSeason() - 1) * totalEpisodes) + progress.getCurrentEpisode();
        int total = totalSeasons * totalEpisodes;

        return Math.min(1.0, (double) watched / total);
    }

    @Override
    public Class<WatchProgress> getSupportedType() {
        return WatchProgress.class;
    }

}