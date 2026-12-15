package com.example.workspace.media_library.service;

import com.example.workspace.auth.model.User;
import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.media_library.exception.MediaAlreadyInLibraryException;
import com.example.workspace.media_library.mapper.UserMediaMapper;
import com.example.workspace.media_library.model.media.*;
import com.example.workspace.media_library.model.media.dto.request.*;
import com.example.workspace.media_library.model.media.dto.response.UserMediaResponseDto;
import com.example.workspace.media_library.repository.UserMediaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserMediaService {

    private final UserMediaRepository userMediaRepository;
    private final MediaService mediaService;
    private final UserMediaMapper userMediaMapper;

    @Transactional(readOnly = true)
    public PageResponse<UserMediaResponseDto> getUserMedia(
            Long userId, int page, int size, MediaStatus status,
            MediaType mediaType, String query, String sortBy, String direction
    ) {
        PageRequest pageable = PageRequest.of(
                page - 1, size, Sort.by(parseDirection(direction), parseSort(sortBy))
        );
        String searchQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        return PageResponse.of(userMediaRepository.search(userId, status, mediaType, searchQuery, pageable)
                .map(userMediaMapper::toDto));
    }

    @Transactional(readOnly = true)
    public UserMediaResponseDto getUserMediaById(Long id, Long userId) {
        return userMediaMapper.toDto(loadOwned(id, userId));
    }

    @Transactional
    public UserMediaResponseDto addToLibrary(UserMediaRequestDto dto, User user) {
        if (userMediaRepository.existsByUserIdAndMediaId(user.getId(), dto.mediaId())) {
            throw new MediaAlreadyInLibraryException(dto.mediaId());
        }
        Media media = mediaService.getByIdAsEntity(dto.mediaId());

        return saveUserMedia(media, dto.status(), dto.rating(), dto.favorite(), user);
    }

    @Transactional
    public UserMediaResponseDto createCustom(CustomMediaRequestDto dto, User user) {
        Media media = mediaService.createEntity(dto.media());

        return saveUserMedia(media, dto.status(), dto.rating(), dto.favorite(), user);
    }

    private UserMediaResponseDto saveUserMedia(
            Media media, MediaStatus status, Integer rating, Boolean favorite, User user
    ) {
        UserMedia entry = new UserMedia();
        entry.setUser(user);
        entry.setMedia(media);
        entry.setStatus(status);
        entry.setRating(rating);
        entry.setFavorite(Boolean.TRUE.equals(favorite));

        return userMediaMapper.toDto(userMediaRepository.save(entry));
    }

    @Transactional
    public UserMediaResponseDto updateUserMedia(Long id, UserMediaRequestDto dto, Long userId) {
        UserMedia entry = loadOwned(id, userId);
        entry.setStatus(dto.status());
        entry.setRating(dto.rating());

        if (dto.favorite() != null) {
            entry.setFavorite(dto.favorite());
        }

        return userMediaMapper.toDto(entry);
    }

    @Transactional
    public void removeFromLibrary(Long id, Long userId) {
        userMediaRepository.delete(loadOwned(id, userId));
    }

    private UserMedia loadOwned(Long id, Long userId) {
        return userMediaRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("UserMedia not found"));
    }

    private Sort.Direction parseDirection(String value) {
        return "ASC".equalsIgnoreCase(value) ? Sort.Direction.ASC : Sort.Direction.DESC;
    }

    private String parseSort(String value) {
        if (value == null) {
            return "createdAt";
        }

        return switch (value.toUpperCase()) {
            case "TITLE" -> "media.title";
            case "RATING" -> "rating";
            default -> "createdAt";
        };
    }

}
