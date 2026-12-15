package com.example.workspace.finance.model.dto;

import com.example.workspace.finance.model.OperationType;

import java.math.BigDecimal;
import java.time.Instant;

public record OperationResponseDto(

        Long id,
        Long accountId,
        OperationType type,
        BigDecimal amount,
        String description,
        Long categoryId,
        String categoryName,
        Instant createdAt

) {
}
