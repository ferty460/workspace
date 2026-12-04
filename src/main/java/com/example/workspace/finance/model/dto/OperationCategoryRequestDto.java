package com.example.workspace.finance.model.dto;

import com.example.workspace.finance.model.OperationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OperationCategoryRequestDto(

        @NotBlank
        @Size(min = 1, max = 64)
        String name,

        @NotNull
        OperationType type

) {
}
