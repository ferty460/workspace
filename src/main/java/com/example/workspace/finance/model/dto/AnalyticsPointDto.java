package com.example.workspace.finance.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AnalyticsPointDto(

        LocalDate date,
        BigDecimal amount

) {
}
