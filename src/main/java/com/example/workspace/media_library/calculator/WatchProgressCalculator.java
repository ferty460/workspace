package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.media.Anime;
import com.example.workspace.media_library.model.media.Cartoon;
import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.media.Series;
import com.example.workspace.media_library.model.progress.WatchProgress;
import org.springframework.stereotype.Component;

@Component
public class WatchProgressCalculator implements ProgressCalculator<WatchProgress> {

    @Override
    public double calculate(WatchProgress progress) {
        Media media = progress.getUserMedia().getMedia();

        Integer totalSeasons = null;
        Integer totalEpisodes = null;

        if (media instanceof Series series) {
            totalSeasons = series.getSeasonCount();
            totalEpisodes = series.getEpisodeCount();
        } else if (media instanceof Cartoon cartoon) {
            totalSeasons = cartoon.getSeasonCount();
            totalEpisodes = cartoon.getEpisodeCount();
        } else if (media instanceof Anime anime) {
            totalSeasons = anime.getSeasonCount();
            totalEpisodes = anime.getEpisodeCount();
        }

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