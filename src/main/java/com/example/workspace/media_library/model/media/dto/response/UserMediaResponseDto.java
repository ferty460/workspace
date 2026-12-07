package com.example.workspace.media_library.model.media.dto.response;

import com.example.workspace.media_library.model.media.MediaStatus;
import com.example.workspace.media_library.model.media.MediaType;
import com.example.workspace.media_library.model.progress.dto.ProgressResponseDto;

public record UserMediaResponseDto(

        Long id,
        Long mediaId,
        String title,
        MediaType mediaType,
        MediaStatus status,
        Integer rating,
        boolean favorite,
        ProgressResponseDto progress

) {
}