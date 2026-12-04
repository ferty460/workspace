package com.example.workspace.finance.controller;

import com.example.workspace.auth.model.UserPrincipal;
import com.example.workspace.finance.model.OperationType;
import com.example.workspace.finance.model.dto.OperationCategoryRequestDto;
import com.example.workspace.finance.model.dto.OperationCategoryResponseDto;
import com.example.workspace.finance.service.OperationCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class OperationCategoryController {

    private final OperationCategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<OperationCategoryResponseDto>> list(
            @RequestParam(required = false) OperationType type,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(categoryService.list(principal.user(), type));
    }

    @PostMapping
    public ResponseEntity<OperationCategoryResponseDto> create(
            @Valid @RequestBody OperationCategoryRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.create(dto, principal.user()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<OperationCategoryResponseDto> rename(
            @PathVariable Long id,
            @Valid @RequestBody OperationCategoryRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(categoryService.rename(id, dto, principal.user().getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        categoryService.delete(id, principal.user().getId());
        return ResponseEntity.noContent().build();
    }

}
