package com.example.workspace.media_library.mapper;

import com.example.workspace.media_library.model.progress.BookProgress;
import com.example.workspace.media_library.model.progress.MediaProgress;
import com.example.workspace.media_library.model.progress.WatchProgress;
import com.example.workspace.media_library.model.progress.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProgressMapper {

    default ProgressResponseDto toDto(MediaProgress progress) {
        if (progress instanceof BookProgress bp) {
            return toDto(bp);
        } else if (progress instanceof WatchProgress wp) {
            return toDto(wp);
        }

        throw new IllegalArgumentException("Unknown progress type: " + progress.getClass());
    }

    default ProgressResponseDto toDto(List<MediaProgress> progressList) {
        if (progressList == null || progressList.isEmpty()) {
            return null;
        }

        return toDto(progressList.getFirst());
    }

    @Mapping(expression = "java(progress.calculatePercent())", target = "percent")
    BookProgressDto toDto(BookProgress progress);

    @Mapping(expression = "java(progress.calculatePercent())", target = "percent")
    WatchProgressDto toDto(WatchProgress progress);

    default BookProgress toBookProgress(BookProgressRequestDto dto) {
        BookProgress progress = new BookProgress();
        progress.setCurrentPage(dto.currentPage());
        progress.setTotalPages(dto.totalPages());

        return progress;
    }

    default WatchProgress toWatchProgress(WatchProgressRequestDto dto) {
        WatchProgress progress = new WatchProgress();
        progress.setCurrentSeason(dto.currentSeason());
        progress.setCurrentEpisode(dto.currentEpisode());
        progress.setTotalSeasons(dto.totalSeasons());
        progress.setTotalEpisodes(dto.totalEpisodes());

        return progress;
    }

}