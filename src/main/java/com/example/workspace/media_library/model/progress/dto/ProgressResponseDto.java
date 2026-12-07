package com.example.workspace.media_library.model.progress.dto;

import com.example.workspace.media_library.model.progress.ProgressType;

import java.time.LocalDate;

public sealed interface ProgressResponseDto
        permits BookProgressDto, WatchProgressDto {

    Long id();
    ProgressType type();
    double percent();
    LocalDate startedAt();
    LocalDate finishedAt();

}