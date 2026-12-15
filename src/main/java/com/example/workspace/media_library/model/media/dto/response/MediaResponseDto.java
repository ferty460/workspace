package com.example.workspace.media_library.model.media.dto.response;

import com.example.workspace.media_library.model.media.MediaType;

import java.time.Instant;

public sealed interface MediaResponseDto
        permits AnimeResponseDto, BookResponseDto, CartoonResponseDto, GameResponseDto, MovieResponseDto, SeriesResponseDto {

    Long id();

    String title();

    String description();

    MediaType type();

    String coverUrl();

    Instant createdAt();

}
