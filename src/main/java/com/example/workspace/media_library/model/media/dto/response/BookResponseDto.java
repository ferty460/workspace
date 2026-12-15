package com.example.workspace.media_library.model.media.dto.response;

import com.example.workspace.media_library.model.media.MediaType;

import java.time.Instant;

public record BookResponseDto(

        Long id,
        String title,
        String description,
        MediaType type, String
        coverUrl,
        String author,
        String isbn,
        Integer pageCount,
        Instant createdAt

) implements MediaResponseDto {
}
