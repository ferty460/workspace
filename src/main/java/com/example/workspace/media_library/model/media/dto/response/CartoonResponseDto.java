package com.example.workspace.media_library.model.media.dto.response;

import com.example.workspace.media_library.model.media.MediaType;

import java.time.Instant;

public record CartoonResponseDto(

        Long id,
        String title,
        String description,
        MediaType type,
        Integer seasonCount,
        Integer episodeCount,
        Instant createdAt

) implements MediaResponseDto {}
