package com.example.workspace.media_library.service;

import com.example.workspace.auth.model.User;
import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.media_library.exception.MediaAlreadyInLibraryException;
import com.example.workspace.media_library.mapper.UserMediaMapper;
import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.media.UserMedia;
import com.example.workspace.media_library.model.media.dto.request.UserMediaRequestDto;
import com.example.workspace.media_library.model.media.dto.response.UserMediaResponseDto;
import com.example.workspace.media_library.repository.UserMediaRepository;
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
public class UserMediaService {

    private final UserMediaRepository userMediaRepository;
    private final MediaService mediaService;
    private final UserMediaMapper userMediaMapper;

    @Transactional(readOnly = true)
    public PageResponse<UserMediaResponseDto> getUserMedia(Long userId, int page, int size) {
        PageRequest pageable = PageRequest.of(
                page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<UserMedia> userMedia = userMediaRepository.findAllByUserId(userId, pageable);

        return PageResponse.of(userMedia.map(userMediaMapper::toDto));
    }

    @Transactional(readOnly = true)
    public UserMediaResponseDto getUserMediaById(Long id, Long userId) {
        UserMedia userMedia = loadOwned(id, userId);
        return userMediaMapper.toDto(userMedia);
    }

    @Transactional
    public UserMediaResponseDto addToLibrary(UserMediaRequestDto dto, User user) {
        if (userMediaRepository.existsByUserIdAndMediaId(user.getId(), dto.mediaId())) {
            throw new MediaAlreadyInLibraryException(dto.mediaId());
        }

        Media media = mediaService.getByIdAsEntity(dto.mediaId());

        UserMedia userMedia = new UserMedia();
        userMedia.setUser(user);
        userMedia.setMedia(media);
        userMedia.setStatus(dto.status());
        userMedia.setRating(dto.rating());
        userMedia.setFavorite(dto.favorite() != null && dto.favorite());

        UserMedia saved = userMediaRepository.save(userMedia);
        log.info("Media added to library: userId={}, mediaId={}, status={}", user.getId(), dto.mediaId(), dto.status());

        return userMediaMapper.toDto(saved);
    }

    @Transactional
    public UserMediaResponseDto updateUserMedia(Long id, UserMediaRequestDto dto, Long userId) {
        UserMedia userMedia = loadOwned(id, userId);

        userMedia.setStatus(dto.status());
        if (dto.rating() != null) {
            userMedia.setRating(dto.rating());
        }
        if (dto.favorite() != null) {
            userMedia.setFavorite(dto.favorite());
        }

        log.info("UserMedia updated: id={}, userId={}, status={}", id, userId, dto.status());
        return userMediaMapper.toDto(userMedia);
    }

    @Transactional
    public void removeFromLibrary(Long id, Long userId) {
        UserMedia userMedia = loadOwned(id, userId);
        userMediaRepository.delete(userMedia);
        log.info("Media removed from library: id={}, userId={}", id, userId);
    }

    private UserMedia loadOwned(Long id, Long userId) {
        return userMediaRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("UserMedia not found"));
    }

}