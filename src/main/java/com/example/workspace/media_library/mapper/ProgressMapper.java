package com.example.workspace.media_library.mapper;

import com.example.workspace.media_library.calculator.ProgressCalculatorRegistry;
import com.example.workspace.media_library.model.progress.BookProgress;
import com.example.workspace.media_library.model.progress.MediaProgress;
import com.example.workspace.media_library.model.progress.WatchProgress;
import com.example.workspace.media_library.model.progress.dto.BookProgressDto;
import com.example.workspace.media_library.model.progress.dto.ProgressResponseDto;
import com.example.workspace.media_library.model.progress.dto.WatchProgressDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring", uses = {ProgressCalculatorRegistry.class})
public interface ProgressMapper {

    default ProgressResponseDto toDto(MediaProgress progress) {
        if (progress instanceof BookProgress bp) return toDto(bp);
        if (progress instanceof WatchProgress wp) return toDto(wp);
        throw new IllegalArgumentException("Unknown progress type: " + progress.getClass());
    }

    default ProgressResponseDto toDto(List<MediaProgress> list) {
        if (list == null || list.isEmpty()) return null;
        return list.stream()
                .filter(p -> p instanceof WatchProgress wp && wp.getTotalEpisodes() != null
                        || p instanceof BookProgress bp && bp.getTotalPages() != null)
                .findFirst()
                .map(this::toDto)
                .orElseGet(() -> toDto(list.getFirst()));
    }

    @Mapping(target = "percent", source = ".")
    BookProgressDto toDto(BookProgress progress);

    @Mapping(target = "percent", source = ".")
    WatchProgressDto toDto(WatchProgress progress);

}