package com.example.workspace.finance.model.dto;

import com.example.workspace.finance.model.OperationType;

import java.math.BigDecimal;
import java.util.List;

public record AnalyticsResponseDto(

        OperationType type,
        BigDecimal total,
        List<AnalyticsPointDto> points,
        List<CategoryAnalyticsDto> categories

) {
}
