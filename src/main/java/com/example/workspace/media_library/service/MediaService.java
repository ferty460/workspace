package com.example.workspace.media_library.service;

import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.media_library.exception.MediaTypeChangeException;
import com.example.workspace.media_library.mapper.MediaMapper;
import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.media.MediaType;
import com.example.workspace.media_library.model.media.dto.request.MediaRequestDto;
import com.example.workspace.media_library.model.media.dto.response.MediaResponseDto;
import com.example.workspace.media_library.repository.MediaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MediaService {

    private final MediaRepository mediaRepository;
    private final MediaMapper mediaMapper;

    @Transactional
    public MediaResponseDto create(MediaRequestDto dto) {
        return mediaMapper.toDto(createEntity(dto));
    }

    @Transactional
    public Media createEntity(MediaRequestDto dto) {
        Media saved = mediaRepository.save(mediaMapper.toEntity(dto));
        log.info("Media created: id={}, type={}, title={}", saved.getId(), saved.getType(), saved.getTitle());

        return saved;
    }

    @Transactional(readOnly = true)
    public MediaResponseDto getById(Long id) {
        return mediaMapper.toDto(mediaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Media not found")));
    }

    @Transactional(readOnly = true)
    public PageResponse<MediaResponseDto> getAll(
            int page, int size, MediaType type, String query, String sortBy, String direction
    ) {
        PageRequest pageable = PageRequest.of(
                page - 1, size, Sort.by(parseDirection(direction), parseSort(sortBy))
        );
        Page<Media> result = mediaRepository.search(type, normalize(query), pageable);

        return PageResponse.of(result.map(mediaMapper::toDto));
    }

    @Transactional
    public MediaResponseDto update(Long id, MediaRequestDto dto) {
        Media existing = mediaRepository.findById(id).orElseThrow(() -> new NotFoundException("Media not found"));

        if (existing.getType() != dto.type()) {
            throw new MediaTypeChangeException(dto.type());
        }

        Media updated = mediaMapper.toEntity(dto);
        updated.setId(existing.getId());
        updated.setCreatedAt(existing.getCreatedAt());
        updated.setUpdatedAt(existing.getUpdatedAt());

        return mediaMapper.toDto(mediaRepository.save(updated));
    }

    @Transactional
    public void delete(Long id) {
        if (!mediaRepository.existsById(id)) {
            throw new NotFoundException("Media not found");
        }

        mediaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Media getByIdAsEntity(Long id) {
        return mediaRepository.findById(id).orElseThrow(() -> new NotFoundException("Media not found"));
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Sort.Direction parseDirection(String value) {
        return "ASC".equalsIgnoreCase(value) ? Sort.Direction.ASC : Sort.Direction.DESC;
    }

    private String parseSort(String value) {
        if (value == null) return "createdAt";

        return switch (value.toUpperCase()) {
            case "TITLE" -> "title";
            case "CREATED_AT" -> "createdAt";
            default -> "createdAt";
        };
    }

}
