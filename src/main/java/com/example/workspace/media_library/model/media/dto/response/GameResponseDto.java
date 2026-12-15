package com.example.workspace.media_library.model.media.dto.response;

import com.example.workspace.media_library.model.media.MediaType;

import java.time.Instant;

public record GameResponseDto(

        Long id,
        String title,
        String description,
        MediaType type,
        String coverUrl,
        String platform,
        String developer,
        Integer playtimeHours,
        Instant createdAt

) implements MediaResponseDto {
}
