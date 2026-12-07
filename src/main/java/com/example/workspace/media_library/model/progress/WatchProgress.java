package com.example.workspace.media_library.model.progress;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Entity
@DiscriminatorValue("WATCH")
@Getter
@Setter
public class WatchProgress extends MediaProgress {

    @Min(1)
    private Integer currentSeason;

    @Min(1)
    private Integer currentEpisode;

    @Min(1)
    private Integer totalSeasons;

    @Min(1)
    private Integer totalEpisodes;

    @Override
    public ProgressType getType() { return ProgressType.WATCH; }

    @Override
    public double calculatePercent() {
        if (totalSeasons == null || totalEpisodes == null) return 0;
        int watched = ((currentSeason - 1) * totalEpisodes) + currentEpisode;
        int total = totalSeasons * totalEpisodes;

        return Math.min(1.0, (double) watched / total);
    }

}
