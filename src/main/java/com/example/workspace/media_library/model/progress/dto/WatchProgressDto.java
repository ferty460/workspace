package com.example.workspace.media_library.model.progress.dto;

import com.example.workspace.media_library.model.progress.ProgressType;

import java.time.LocalDate;

public record WatchProgressDto(

        Long id,
        ProgressType type,
        Integer currentSeason,
        Integer currentEpisode,
        Integer totalSeasons,
        Integer totalEpisodes,
        Integer watchedEpisodes,
        double percent,
        LocalDate startedAt,
        LocalDate finishedAt

) implements ProgressResponseDto {
}