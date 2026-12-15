package com.example.workspace.finance.model.dto;

import java.math.BigDecimal;

public record CategoryAnalyticsDto(

        Long categoryId,
        String categoryName,
        BigDecimal amount

) {
}
