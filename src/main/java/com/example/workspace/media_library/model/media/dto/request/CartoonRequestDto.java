package com.example.workspace.media_library.model.media.dto.request;

import com.example.workspace.media_library.model.media.MediaType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CartoonRequestDto(

        @NotBlank
        @Size(max = 255)
        String title,

        @Size(max = 4096)
        String description,

        Integer seasonCount,

        Integer episodeCount

) implements MediaRequestDto {

    @Override
    public MediaType type() {
        return MediaType.CARTOON;
    }

}
