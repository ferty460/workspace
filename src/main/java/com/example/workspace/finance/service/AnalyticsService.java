package com.example.workspace.finance.service;

import com.example.workspace.finance.model.AnalyticsGroupBy;
import com.example.workspace.finance.model.OperationType;
import com.example.workspace.finance.model.dto.AnalyticsPointDto;
import com.example.workspace.finance.model.dto.AnalyticsResponseDto;
import com.example.workspace.finance.model.dto.CategoryAnalyticsDto;
import com.example.workspace.finance.repository.AccountRepository;
import com.example.workspace.finance.repository.AnalyticsRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final AccountRepository accountRepository;

    public AnalyticsResponseDto getOperationsAnalytics(
            Long ownerId,
            OperationType type,
            LocalDate from,
            LocalDate to,
            AnalyticsGroupBy groupBy,
            Long accountId
    ) {
        validatePeriod(from, to);

        if (accountId != null) {
            validateAccountOwnership(accountId, ownerId);
        }

        Instant fromInstant = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInstant = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        String postgresGroupBy = groupBy.getName();
        BigDecimal total = analyticsRepository.getTotal(ownerId, type.name(), fromInstant, toInstant, accountId);

        List<AnalyticsPointDto> points = analyticsRepository.getAmountsByPeriod(
                ownerId, type.name(), fromInstant,
                toInstant, postgresGroupBy, accountId
        ).stream()
                .map(this::mapPoint)
                .toList();

        List<CategoryAnalyticsDto> categories = analyticsRepository.getAmountsByCategory(
                ownerId, type.name(), fromInstant, toInstant, accountId
        ).stream()
                .map(this::mapCategory)
                .toList();

        return new AnalyticsResponseDto(type, total, points, categories);
    }

    private void validatePeriod(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Period boundaries must not be null");
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' must not be after 'to'");
        }
    }

    private void validateAccountOwnership(Long accountId, Long ownerId) {
        boolean exists = accountRepository.existsByIdAndOwnerId(accountId, ownerId);

        if (!exists) {
            throw new EntityNotFoundException("Account not found");
        }
    }

    private AnalyticsPointDto mapPoint(Object[] row) {
        LocalDate date = ((Instant) row[0]).atZone(ZoneOffset.UTC).toLocalDate();
        BigDecimal amount = (BigDecimal) row[1];

        return new AnalyticsPointDto(date, amount);
    }

    private CategoryAnalyticsDto mapCategory(Object[] row) {
        Long categoryId = row[0] != null ? ((Number) row[0]).longValue() : null;

        String categoryName = (String) row[1];
        BigDecimal amount = (BigDecimal) row[2];

        return new CategoryAnalyticsDto(categoryId, categoryName, amount);
    }

}
