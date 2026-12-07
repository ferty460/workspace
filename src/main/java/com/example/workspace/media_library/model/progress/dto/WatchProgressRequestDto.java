package com.example.workspace.media_library.model.progress.dto;

import com.example.workspace.media_library.model.progress.ProgressType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record WatchProgressRequestDto(

        @NotNull
        @Min(1)
        Integer currentSeason,

        @NotNull
        @Min(1)
        Integer currentEpisode,

        @NotNull
        @Min(1)
        Integer totalSeasons,

        @NotNull
        @Min(1)
        Integer totalEpisodes

) {

    public ProgressType getType() { return ProgressType.WATCH; }

}
