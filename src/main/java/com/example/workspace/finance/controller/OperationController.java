package com.example.workspace.finance.controller;

import com.example.workspace.auth.model.UserPrincipal;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.finance.model.dto.OperationRequestDto;
import com.example.workspace.finance.model.dto.OperationResponseDto;
import com.example.workspace.finance.service.OperationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operations")
@RequiredArgsConstructor
public class OperationController {

    private final OperationService operationService;

    @GetMapping
    public ResponseEntity<PageResponse<OperationResponseDto>> list(
            @RequestParam(required = false) Long accountId,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(operationService.getAll(accountId, principal.user().getId(), page, size));
    }

    @GetMapping("/{operationId}")
    public ResponseEntity<OperationResponseDto> get(
            @PathVariable Long operationId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(
                operationService.getById(operationId, principal.user().getId()));
    }

    @PostMapping
    public ResponseEntity<OperationResponseDto> create(
            @RequestParam Long accountId,
            @Valid @RequestBody OperationRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(operationService.create(accountId, dto, principal.user().getId()));
    }

    @PatchMapping("/{operationId}")
    public ResponseEntity<OperationResponseDto> update(
            @PathVariable Long operationId,
            @Valid @RequestBody OperationRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(operationService.update(operationId, dto, principal.user().getId()));
    }

    @DeleteMapping("/{operationId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long operationId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        operationService.delete(operationId, principal.user().getId());
        return ResponseEntity.noContent().build();
    }

}
