package com.example.workspace.media_library.mapper;

import com.example.workspace.media_library.calculator.ProgressCalculatorRegistry;
import com.example.workspace.media_library.model.progress.BookProgress;
import com.example.workspace.media_library.model.progress.MediaProgress;
import com.example.workspace.media_library.model.progress.WatchProgress;
import com.example.workspace.media_library.model.progress.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ProgressCalculatorRegistry.class})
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

    @Mapping(source = "progress", target = "percent")
    BookProgressDto toDto(BookProgress progress);

    @Mapping(source = "progress", target = "percent")
    WatchProgressDto toDto(WatchProgress progress);

    void updateBookProgressFromDto(BookProgressRequestDto dto, @MappingTarget BookProgress progress);
    void updateWatchProgressFromDto(WatchProgressRequestDto dto, @MappingTarget WatchProgress progress);

}