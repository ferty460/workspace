package com.example.workspace.media_library.controller;

import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.media_library.model.media.MediaType;
import com.example.workspace.media_library.model.media.dto.request.MediaRequestDto;
import com.example.workspace.media_library.model.media.dto.response.MediaResponseDto;
import com.example.workspace.media_library.service.MediaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
public class MediaController {

    private final MediaService mediaService;

    @PostMapping
    public ResponseEntity<MediaResponseDto> create(@Valid @RequestBody MediaRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mediaService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MediaResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(mediaService.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<MediaResponseDto>> getAll(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) MediaType type
    ) {
        return ResponseEntity.ok(mediaService.getAll(page, size, type));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MediaResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody MediaRequestDto dto
    ) {
        return ResponseEntity.ok(mediaService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        mediaService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
