package com.example.workspace.media_library.model.progress.dto;

import com.example.workspace.media_library.model.progress.ProgressType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BookProgressRequestDto(

        @NotNull
        @Min(0)
        Integer currentPage,

        @NotNull
        @Min(1)
        Integer totalPages

) {

    public ProgressType getType() {
        return ProgressType.BOOK;
    }

}
