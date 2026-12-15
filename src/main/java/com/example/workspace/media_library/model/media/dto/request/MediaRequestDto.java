package com.example.workspace.media_library.model.media.dto.request;

import com.example.workspace.media_library.model.media.MediaType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = BookRequestDto.class, name = "BOOK"),
        @JsonSubTypes.Type(value = MovieRequestDto.class, name = "MOVIE"),
        @JsonSubTypes.Type(value = SeriesRequestDto.class, name = "SERIES"),
        @JsonSubTypes.Type(value = CartoonRequestDto.class, name = "CARTOON"),
        @JsonSubTypes.Type(value = AnimeRequestDto.class, name = "ANIME"),
        @JsonSubTypes.Type(value = GameRequestDto.class, name = "GAME")
})
public sealed interface MediaRequestDto
        permits AnimeRequestDto, BookRequestDto, CartoonRequestDto, GameRequestDto, MovieRequestDto, SeriesRequestDto {

    @NotBlank
    @Size(max = 255)
    String title();

    @Size(max = 4096)
    String description();

    @Size(max = 2048)
    String coverUrl();

    MediaType type();

}
