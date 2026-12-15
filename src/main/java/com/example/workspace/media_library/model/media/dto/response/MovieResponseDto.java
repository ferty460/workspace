package com.example.workspace.media_library.model.media.dto.response;

import com.example.workspace.media_library.model.media.MediaType;

import java.time.Instant;

public record MovieResponseDto(

        Long id,
        String title,
        String description,
        MediaType type,
        String coverUrl,
        Integer durationMinutes,
        Instant createdAt

) implements MediaResponseDto {
}
