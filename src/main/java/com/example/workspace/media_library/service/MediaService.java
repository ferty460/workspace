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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
        Media media = mediaMapper.toEntity(dto);
        Media saved = mediaRepository.save(media);
        log.info("Media created: id={}, type={}, title={}",
                saved.getId(), saved.getType(), saved.getTitle());
        return mediaMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public MediaResponseDto getById(Long id) {
        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Media not found"));
        return mediaMapper.toDto(media);
    }

    @Transactional(readOnly = true)
    public PageResponse<MediaResponseDto> getAll(int page, int size, MediaType type) {
        PageRequest pageable = PageRequest.of(
                page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Media> mediaPage;
        if (type != null) {
            mediaPage = mediaRepository.findAllByType(type, pageable);
        } else {
            mediaPage = mediaRepository.findAll(pageable);
        }

        return PageResponse.of(mediaPage.map(mediaMapper::toDto));
    }

    @Transactional
    public MediaResponseDto update(Long id, MediaRequestDto dto) {
        Media existing = mediaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Media not found"));

        if (existing.getType() != dto.type()) {
            throw new MediaTypeChangeException(dto.type());
        }

        Media updated = mediaMapper.toEntity(dto);
        updated.setId(existing.getId());
        updated.setCreatedAt(existing.getCreatedAt());
        updated.setUpdatedAt(existing.getUpdatedAt());

        Media saved = mediaRepository.save(updated);
        log.info("Media updated: id={}, type={}, title={}", saved.getId(), saved.getType(), saved.getTitle());

        return mediaMapper.toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!mediaRepository.existsById(id)) {
            throw new NotFoundException("Media not found");
        }
        mediaRepository.deleteById(id);
        log.info("Media deleted: id={}", id);
    }

    public Media getByIdAsEntity(Long id) {
        return mediaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Media not found"));
    }

}