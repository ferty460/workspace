package com.example.workspace.media_library.model.progress.dto;

import com.example.workspace.media_library.model.progress.ProgressType;

import java.time.LocalDate;

public record BookProgressDto(

        Long id,
        ProgressType type,
        Integer currentPage,
        Integer totalPages,
        double percent,
        LocalDate startedAt,
        LocalDate finishedAt

) implements ProgressResponseDto {
}