package com.example.workspace.media_library.model.media.dto.request;

import com.example.workspace.media_library.model.media.MediaType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GameRequestDto(

        @NotBlank @Size(max = 255)
        String title,

        @Size(max = 4096)
        String description,

        @Size(max = 2048)
        String coverUrl,

        String platform,
        String developer,
        Integer playtimeHours

) implements MediaRequestDto {

    @Override
    public MediaType type() {
        return MediaType.GAME;
    }

}
