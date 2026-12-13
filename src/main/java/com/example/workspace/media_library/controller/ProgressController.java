package com.example.workspace.media_library.controller;

import com.example.workspace.auth.model.UserPrincipal;
import com.example.workspace.media_library.model.progress.dto.BookProgressRequestDto;
import com.example.workspace.media_library.model.progress.dto.ProgressResponseDto;
import com.example.workspace.media_library.model.progress.dto.WatchProgressRequestDto;
import com.example.workspace.media_library.service.ProgressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/media-library/{userMediaId}/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    @GetMapping
    public ResponseEntity<ProgressResponseDto> getProgress(
            @PathVariable Long userMediaId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(progressService.getProgress(userMediaId, principal.user().getId()));
    }

    @PatchMapping("/book")
    public ResponseEntity<ProgressResponseDto> updateBookProgress(
            @PathVariable Long userMediaId,
            @Valid @RequestBody BookProgressRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(progressService.updateBookProgress(userMediaId, dto, principal.user().getId()));
    }

    @PatchMapping("/watch")
    public ResponseEntity<ProgressResponseDto> updateWatchProgress(
            @PathVariable Long userMediaId,
            @Valid @RequestBody WatchProgressRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(progressService.updateWatchProgress(userMediaId, dto, principal.user().getId()));
    }

}