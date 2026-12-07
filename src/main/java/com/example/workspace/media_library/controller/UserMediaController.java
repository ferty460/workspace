package com.example.workspace.media_library.controller;

import com.example.workspace.auth.model.UserPrincipal;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.media_library.model.media.dto.request.UserMediaRequestDto;
import com.example.workspace.media_library.model.media.dto.response.UserMediaResponseDto;
import com.example.workspace.media_library.service.UserMediaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/media-library")
@RequiredArgsConstructor
public class UserMediaController {

    private final UserMediaService userMediaService;

    @GetMapping
    public ResponseEntity<PageResponse<UserMediaResponseDto>> getUserMedia(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(userMediaService.getUserMedia(principal.user().getId(), page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserMediaResponseDto> getUserMediaById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(userMediaService.getUserMediaById(id, principal.user().getId()));
    }

    @PostMapping
    public ResponseEntity<UserMediaResponseDto> addToLibrary(
            @Valid @RequestBody UserMediaRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userMediaService.addToLibrary(dto, principal.user()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserMediaResponseDto> updateUserMedia(
            @PathVariable Long id,
            @Valid @RequestBody UserMediaRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(userMediaService.updateUserMedia(id, dto, principal.user().getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFromLibrary(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        userMediaService.removeFromLibrary(id, principal.user().getId());
        return ResponseEntity.noContent().build();
    }

}