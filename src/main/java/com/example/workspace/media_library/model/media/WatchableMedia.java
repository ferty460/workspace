package com.example.workspace.media_library.model.media;

import java.util.List;

public interface WatchableMedia {

    List<Season> getSeasons();

    default int getTotalSeasons() {
        return getSeasons() == null ? 0 : getSeasons().size();
    }

    default int getTotalEpisodes() {
        if (getSeasons() == null) return 0;

        return getSeasons().stream()
                .mapToInt(Season::getEpisodeCount)
                .sum();
    }

    default int getEpisodesInSeason(int seasonNumber) {
        if (getSeasons() == null) return 0;

        return getSeasons().stream()
                .filter(s -> s.getSeasonNumber() == seasonNumber)
                .findFirst()
                .map(Season::getEpisodeCount)
                .orElse(0);
    }

}