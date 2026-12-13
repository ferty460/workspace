package com.example.workspace.media_library.service;

import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.media_library.calculator.ProgressCalculatorRegistry;
import com.example.workspace.media_library.exception.InvalidProgressTypeException;
import com.example.workspace.media_library.exception.InvalidProgressValueException;
import com.example.workspace.media_library.mapper.ProgressMapper;
import com.example.workspace.media_library.model.media.*;
import com.example.workspace.media_library.model.progress.BookProgress;
import com.example.workspace.media_library.model.progress.MediaProgress;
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
import java.util.function.Supplier;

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

        Book book = (Book) userMedia.getMedia();
        validateBookProgressBounds(dto.currentPage(), book.getPageCount());

        BookProgress progress = getOrCreateProgress(userMedia, BookProgress.class, BookProgress::new);
        progress.setCurrentPage(dto.currentPage());
        progress.setTotalPages(book.getPageCount());

        updateProgressStatus(progress, userMedia);

        BookProgress saved = progressRepository.save(progress);
        log.info("Book progress updated: userMediaId={}, page={}/{}",
                userMediaId, dto.currentPage(), book.getPageCount());

        return progressMapper.toDto(saved);
    }

    @Transactional
    public ProgressResponseDto updateWatchProgress(Long userMediaId, WatchProgressRequestDto dto, Long userId) {
        UserMedia userMedia = loadOwned(userMediaId, userId);
        validateMediaType(userMedia, MediaType.SERIES, MediaType.CARTOON, MediaType.ANIME);

        WatchableMedia media = (WatchableMedia) userMedia.getMedia();
        validateWatchProgressBounds(dto.currentSeason(), dto.currentEpisode(), media);

        WatchProgress progress = getOrCreateProgress(userMedia, WatchProgress.class, WatchProgress::new);
        progress.setCurrentSeason(dto.currentSeason());
        progress.setCurrentEpisode(dto.currentEpisode());
        progress.setTotalEpisodes(media.getEpisodeCount());
        progress.setTotalSeasons(media.getSeasonCount());

        updateProgressStatus(progress, userMedia);

        WatchProgress saved = progressRepository.save(progress);
        log.info("Watch progress updated: userMediaId={}, S{}E{}",
                userMediaId, dto.currentSeason(), dto.currentEpisode());

        return progressMapper.toDto(saved);
    }

    private <T extends MediaProgress> T getOrCreateProgress(UserMedia userMedia, Class<T> progressClass, Supplier<T> creator) {
        return userMedia.getProgressList().stream()
                .filter(p -> p.getClass().equals(progressClass))
                .map(p -> (T) p)
                .findFirst()
                .orElseGet(() -> {
                    T newProgress = creator.get();
                    newProgress.setUserMedia(userMedia);
                    userMedia.getProgressList().add(newProgress);
                    return newProgress;
                });
    }

    private void updateProgressStatus(MediaProgress progress, UserMedia userMedia) {
        if (progress.getStartedAt() == null) {
            progress.setStartedAt(LocalDate.now());
        }

        if (calculatorRegistry.calculatePercent(progress) >= 1.0) {
            progress.setFinishedAt(LocalDate.now());
            userMedia.setStatus(MediaStatus.COMPLETED);
        } else if (userMedia.getStatus() == MediaStatus.COMPLETED) {
            progress.setFinishedAt(null);
            userMedia.setStatus(MediaStatus.IN_PROGRESS);
        }
    }

    private void validateBookProgressBounds(Integer currentPage, Integer totalPages) {
        if (currentPage == null || currentPage < 0) {
            throw new InvalidProgressValueException("Current page must be >= 0");
        }
        if (totalPages != null && currentPage > totalPages) {
            throw new InvalidProgressValueException(
                    "Current page (" + currentPage + ") cannot exceed total pages (" + totalPages + ")"
            );
        }
    }

    private void validateWatchProgressBounds(Integer currentSeason, Integer currentEpisode, WatchableMedia media) {
        if (currentSeason == null || currentSeason < 1) {
            throw new InvalidProgressValueException("Current season must be >= 1");
        }
        if (currentEpisode == null || currentEpisode < 1) {
            throw new InvalidProgressValueException("Current episode must be >= 1");
        }

        Integer totalSeasons = media.getSeasonCount();
        Integer totalEpisodes = media.getEpisodeCount();

        if (totalSeasons != null && currentSeason > totalSeasons) {
            throw new InvalidProgressValueException(
                    "Current season (" + currentSeason + ") cannot exceed total seasons (" + totalSeasons + ")"
            );
        }
        if (totalEpisodes != null && currentEpisode > totalEpisodes) {
            throw new InvalidProgressValueException(
                    "Current episode (" + currentEpisode + ") cannot exceed episodes per season (" + totalEpisodes + ")"
            );
        }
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