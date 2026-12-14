package com.example.workspace.media_library.model.media.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SeasonRequestDto(

        @NotNull
        @Min(1)
        Integer seasonNumber,

        @NotNull
        @Min(1)
        Integer episodeCount

) {}
