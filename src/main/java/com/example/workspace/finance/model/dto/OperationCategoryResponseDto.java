package com.example.workspace.finance.model.dto;

import com.example.workspace.finance.model.OperationType;

public record OperationCategoryResponseDto(

        Long id,
        String name,
        OperationType type

) {
}
