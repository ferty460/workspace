package com.example.workspace.media_library.service;

import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.media_library.calculator.ProgressCalculatorRegistry;
import com.example.workspace.media_library.exception.InvalidProgressTypeException;
import com.example.workspace.media_library.mapper.ProgressMapper;
import com.example.workspace.media_library.model.media.Book;
import com.example.workspace.media_library.model.media.MediaStatus;
import com.example.workspace.media_library.model.media.MediaType;
import com.example.workspace.media_library.model.media.UserMedia;
import com.example.workspace.media_library.model.progress.BookProgress;
import com.example.workspace.media_library.model.progress.WatchProgress;
import com.example.workspace.media_library.model.progress.dto.BookProgressRequestDto;
import com.example.workspace.media_library.model.progress.dto.ProgressResponseDto;
import com.example.workspace.media_library.model.progress.dto.WatchProgressRequestDto;
import com.example.workspace.media_library.repository.MediaProgressRepository;
import com.example.workspace.media_library.repository.UserMediaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgressService {

    private final UserMediaRepository userMediaRepository;
    private final MediaProgressRepository progressRepository;
    private final ProgressMapper progressMapper;
    private final ProgressCalculatorRegistry calculatorRegistry;

    @Transactional(readOnly = true)
    public ProgressResponseDto getProgress(Long userMediaId, Long userId) {
        UserMedia userMedia = loadOwned(userMediaId, userId);

        if (userMedia.getProgressList() == null || userMedia.getProgressList().isEmpty()) {
            throw new NotFoundException("Progress not found for userMediaId=" + userMediaId);
        }

        return progressMapper.toDto(userMedia.getProgressList());
    }

    @Transactional
    public ProgressResponseDto updateBookProgress(Long userMediaId, BookProgressRequestDto dto, Long userId) {
        UserMedia userMedia = loadOwned(userMediaId, userId);
        validateMediaType(userMedia, MediaType.BOOK);

        BookProgress progress = getOrCreateBookProgress(userMedia);
        progressMapper.updateBookProgressFromDto(dto, progress);

        if (progress.getStartedAt() == null) {
            progress.setStartedAt(LocalDate.now());
        }

        if (calculatorRegistry.calculatePercent(progress) >= 1.0) {
            progress.setFinishedAt(LocalDate.now());
            userMedia.setStatus(MediaStatus.COMPLETED);
        }

        BookProgress saved = progressRepository.save(progress);
        log.info("Book progress updated: userMediaId={}, page={}/{}",
                userMediaId, dto.currentPage(), ((Book) userMedia.getMedia()).getPageCount());

        return progressMapper.toDto(saved);
    }

    @Transactional
    public ProgressResponseDto updateWatchProgress(Long userMediaId, WatchProgressRequestDto dto, Long userId) {
        UserMedia userMedia = loadOwned(userMediaId, userId);
        validateMediaType(userMedia, MediaType.SERIES, MediaType.CARTOON, MediaType.ANIME);

        WatchProgress progress = getOrCreateWatchProgress(userMedia);
        progressMapper.updateWatchProgressFromDto(dto, progress);

        if (progress.getStartedAt() == null) {
            progress.setStartedAt(LocalDate.now());
        }

        if (calculatorRegistry.calculatePercent(progress) >= 1.0) {
            progress.setFinishedAt(LocalDate.now());
            userMedia.setStatus(MediaStatus.COMPLETED);
        }

        WatchProgress saved = progressRepository.save(progress);
        log.info("Watch progress updated: userMediaId={}, S{}E{}",
                userMediaId, dto.currentSeason(), dto.currentEpisode());

        return progressMapper.toDto(saved);
    }

    private BookProgress getOrCreateBookProgress(UserMedia userMedia) {
        return userMedia.getProgressList().stream()
                .filter(p -> p instanceof BookProgress)
                .map(p -> (BookProgress) p)
                .findFirst()
                .orElseGet(() -> {
                    BookProgress newProgress = new BookProgress();
                    newProgress.setUserMedia(userMedia);
                    userMedia.getProgressList().add(newProgress);
                    return newProgress;
                });
    }

    private WatchProgress getOrCreateWatchProgress(UserMedia userMedia) {
        return userMedia.getProgressList().stream()
                .filter(p -> p instanceof WatchProgress)
                .map(p -> (WatchProgress) p)
                .findFirst()
                .orElseGet(() -> {
                    WatchProgress newProgress = new WatchProgress();
                    newProgress.setUserMedia(userMedia);
                    userMedia.getProgressList().add(newProgress);
                    return newProgress;
                });
    }

    private void validateMediaType(UserMedia userMedia, MediaType... allowedTypes) {
        MediaType actualType = userMedia.getMedia().getType();
        for (MediaType allowed : allowedTypes) {
            if (actualType == allowed) return;
        }
        throw new InvalidProgressTypeException(actualType);
    }

    private UserMedia loadOwned(Long id, Long userId) {
        return userMediaRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("UserMedia not found"));
    }

}