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

    @Override
    public ProgressType getType() {
        return ProgressType.WATCH;
    }

}
