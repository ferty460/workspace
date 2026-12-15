package com.example.workspace.media_library.model.media.dto.request;

import com.example.workspace.media_library.model.media.MediaStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CustomMediaRequestDto(

        @NotNull
        @Valid
        MediaRequestDto media,

        @NotNull
        MediaStatus status,

        @Min(1)
        @Max(10)
        Integer rating,

        Boolean favorite

) {

}
