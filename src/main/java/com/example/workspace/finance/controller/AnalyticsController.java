package com.example.workspace.finance.controller;

import com.example.workspace.auth.model.UserPrincipal;
import com.example.workspace.finance.model.AnalyticsGroupBy;
import com.example.workspace.finance.model.OperationType;
import com.example.workspace.finance.model.dto.AnalyticsResponseDto;
import com.example.workspace.finance.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/operations")
    public ResponseEntity<AnalyticsResponseDto> getOperationsAnalytics(
            @RequestParam OperationType type,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            @RequestParam(defaultValue = "DAY") AnalyticsGroupBy groupBy,
            @RequestParam(required = false) Long accountId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AnalyticsResponseDto response = analyticsService.getOperationsAnalytics(
                principal.user().getId(),
                type, from, to, groupBy, accountId
        );

        return ResponseEntity.ok(response);
    }

}
