package com.example.workspace.media_library.service;

import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.media_library.calculator.ProgressCalculatorRegistry;
import com.example.workspace.media_library.exception.InvalidProgressTypeException;
import com.example.workspace.media_library.exception.InvalidProgressValueException;
import com.example.workspace.media_library.mapper.ProgressMapper;
import com.example.workspace.media_library.model.media.*;
import com.example.workspace.media_library.model.progress.BookProgress;
import com.example.workspace.media_library.model.progress.WatchProgress;
import com.example.workspace.media_library.model.progress.dto.*;
import com.example.workspace.media_library.repository.MediaProgressRepository;
import com.example.workspace.media_library.repository.UserMediaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProgressService")
class ProgressServiceTest {

    @Mock UserMediaRepository userMediaRepository;
    @Mock MediaProgressRepository progressRepository;
    @Mock ProgressMapper progressMapper;
    @Mock ProgressCalculatorRegistry calculatorRegistry;
    @InjectMocks ProgressService progressService;

    private UserMedia userMediaWithBook(Long id) {
        UserMedia um = new UserMedia();
        um.setId(id);

        Book book = new Book();
        book.setId(5L);
        book.setTitle("Book");
        book.setType(MediaType.BOOK);
        book.setPageCount(300);

        um.setMedia(book);
        um.setStatus(MediaStatus.IN_PROGRESS);
        um.setProgressList(new ArrayList<>());

        return um;
    }

    private UserMedia userMediaWithSeries(Long id) {
        UserMedia um = new UserMedia();
        um.setId(id);

        Series series = new Series();
        series.setId(5L);
        series.setTitle("Series");
        series.setType(MediaType.SERIES);

        Season s1 = new Season();
        s1.setSeasonNumber(1);
        s1.setEpisodeCount(10);
        s1.setMedia(series);

        Season s2 = new Season();
        s2.setSeasonNumber(2);
        s2.setEpisodeCount(12);
        s2.setMedia(series);

        series.setSeasons(List.of(s1, s2));

        um.setMedia(series);
        um.setStatus(MediaStatus.IN_PROGRESS);
        um.setProgressList(new ArrayList<>());

        return um;
    }

    @Nested
    @DisplayName("getProgress")
    class GetProgress {

        @Test
        @DisplayName("returns progress when exists")
        void returnsProgressWhenExists() {
            UserMedia um = userMediaWithBook(10L);
            BookProgress progress = new BookProgress();
            progress.setId(1L);
            progress.setUserMedia(um);
            progress.setCurrentPage(150);
            progress.setTotalPages(300);
            um.setProgressList(List.of(progress));

            BookProgressDto dto = new BookProgressDto(
                    1L, com.example.workspace.media_library.model.progress.ProgressType.BOOK,
                    150, 300, 0.5, LocalDate.now(), null
            );

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(progressMapper.toDto(any(List.class))).thenReturn(dto);

            ProgressResponseDto result = progressService.getProgress(10L, 1L);

            assertThat(result).isSameAs(dto);
        }

        @Test
        @DisplayName("throws NotFoundException when progress list empty")
        void throwsWhenEmpty() {
            UserMedia um = userMediaWithBook(10L);
            um.setProgressList(new ArrayList<>());
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.getProgress(10L, 1L))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        @DisplayName("throws NotFoundException when user media missing")
        void throwsWhenMissing() {
            when(userMediaRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> progressService.getProgress(99L, 1L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

    @Nested
    @DisplayName("updateBookProgress")
    class UpdateBookProgress {

        @Test
        @DisplayName("creates new progress when none exists")
        void createsNewWhenNoneExists() {
            UserMedia um = userMediaWithBook(10L);
            BookProgressRequestDto dto = new BookProgressRequestDto(150);
            BookProgress saved = new BookProgress();
            saved.setId(1L);
            saved.setUserMedia(um);
            saved.setCurrentPage(150);
            saved.setTotalPages(300);

            BookProgressDto responseDto = new BookProgressDto(
                    1L, com.example.workspace.media_library.model.progress.ProgressType.BOOK,
                    150, 300, 0.5, LocalDate.now(), null
            );

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(progressRepository.save(any(BookProgress.class))).thenReturn(saved);
            when(calculatorRegistry.calculatePercent(any(BookProgress.class))).thenReturn(0.5);
            when(progressMapper.toDto(saved)).thenReturn(responseDto);

            ProgressResponseDto result = progressService.updateBookProgress(10L, dto, 1L);

            assertThat(result).isSameAs(responseDto);
            assertThat(um.getProgressList()).hasSize(1);
            BookProgress created = (BookProgress) um.getProgressList().getFirst();
            assertThat(created.getCurrentPage()).isEqualTo(150);
            assertThat(created.getTotalPages()).isEqualTo(300);
            assertThat(created.getStartedAt()).isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("updates existing progress")
        void updatesExisting() {
            UserMedia um = userMediaWithBook(10L);
            BookProgress saved = new BookProgress();
            saved.setId(1L);
            saved.setUserMedia(um);
            saved.setCurrentPage(100);
            saved.setTotalPages(300);
            saved.setStartedAt(LocalDate.now().minusDays(5));
            um.setProgressList(List.of(saved));

            BookProgressRequestDto dto = new BookProgressRequestDto(200);

            BookProgressDto responseDto = new BookProgressDto(
                    1L, com.example.workspace.media_library.model.progress.ProgressType.BOOK,
                    200, 300, 0.67, LocalDate.now().minusDays(5), null
            );

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(progressRepository.save(saved)).thenReturn(saved);
            when(calculatorRegistry.calculatePercent(saved)).thenReturn(0.67);
            when(progressMapper.toDto(saved)).thenReturn(responseDto);

            progressService.updateBookProgress(10L, dto, 1L);

            assertThat(saved.getCurrentPage()).isEqualTo(200);
            assertThat(saved.getStartedAt()).isEqualTo(LocalDate.now().minusDays(5));
        }

        @Test
        @DisplayName("sets status to COMPLETED when progress is 100%")
        void setsCompletedWhen100Percent() {
            UserMedia um = userMediaWithBook(10L);
            BookProgressRequestDto dto = new BookProgressRequestDto(300);
            BookProgress saved = new BookProgress();
            saved.setId(1L);
            saved.setUserMedia(um);
            saved.setCurrentPage(300);
            saved.setTotalPages(300);

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(progressRepository.save(any(BookProgress.class))).thenReturn(saved);
            when(calculatorRegistry.calculatePercent(any(BookProgress.class))).thenReturn(1.0);

            progressService.updateBookProgress(10L, dto, 1L);

            assertThat(um.getStatus()).isEqualTo(MediaStatus.COMPLETED);
            BookProgress created = (BookProgress) um.getProgressList().getFirst();
            assertThat(created.getFinishedAt()).isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("reverts status to IN_PROGRESS when progress drops below 100%")
        void revertsToInProgress() {
            UserMedia um = userMediaWithBook(10L);
            um.setStatus(MediaStatus.COMPLETED);
            BookProgress existing = new BookProgress();
            existing.setId(1L);
            existing.setUserMedia(um);
            existing.setCurrentPage(300);
            existing.setTotalPages(300);
            existing.setFinishedAt(LocalDate.now().minusDays(1));
            um.setProgressList(List.of(existing));

            BookProgressRequestDto dto = new BookProgressRequestDto(200);

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(progressRepository.save(existing)).thenReturn(existing);
            when(calculatorRegistry.calculatePercent(existing)).thenReturn(0.67);

            progressService.updateBookProgress(10L, dto, 1L);

            assertThat(um.getStatus()).isEqualTo(MediaStatus.IN_PROGRESS);
            assertThat(existing.getFinishedAt()).isNull();
        }

        @Test
        @DisplayName("throws InvalidProgressValueException when page exceeds total")
        void throwsWhenPageExceedsTotal() {
            UserMedia um = userMediaWithBook(10L);
            BookProgressRequestDto dto = new BookProgressRequestDto(400);
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.updateBookProgress(10L, dto, 1L))
                    .isInstanceOf(InvalidProgressValueException.class);
        }

        @Test
        @DisplayName("throws InvalidProgressValueException when page is negative")
        void throwsWhenPageNegative() {
            UserMedia um = userMediaWithBook(10L);
            BookProgressRequestDto dto = new BookProgressRequestDto(-1);
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.updateBookProgress(10L, dto, 1L))
                    .isInstanceOf(InvalidProgressValueException.class);
        }

        @Test
        @DisplayName("throws InvalidProgressTypeException when media is not a book")
        void throwsWhenNotBook() {
            UserMedia um = userMediaWithSeries(10L);
            BookProgressRequestDto dto = new BookProgressRequestDto(150);
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.updateBookProgress(10L, dto, 1L))
                    .isInstanceOf(InvalidProgressTypeException.class);
        }

    }

    @Nested
    @DisplayName("updateWatchProgress")
    class UpdateWatchProgress {

        @Test
        @DisplayName("creates new watch progress")
        void createsNewWatchProgress() {
            UserMedia um = userMediaWithSeries(10L);
            WatchProgressRequestDto dto = new WatchProgressRequestDto(1, 5);
            WatchProgress saved = new WatchProgress();
            saved.setId(1L);
            saved.setUserMedia(um);
            saved.setCurrentSeason(1);
            saved.setCurrentEpisode(5);
            saved.setTotalSeasons(2);
            saved.setTotalEpisodes(22);
            saved.setWatchedEpisodes(5);

            WatchProgressDto responseDto = new WatchProgressDto(
                    1L, com.example.workspace.media_library.model.progress.ProgressType.WATCH,
                    1, 5, 2, 22, 5, 0.23, LocalDate.now(), null
            );

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(progressRepository.save(any(WatchProgress.class))).thenReturn(saved);
            when(calculatorRegistry.calculatePercent(any(WatchProgress.class))).thenReturn(0.23);
            when(progressMapper.toDto(saved)).thenReturn(responseDto);

            ProgressResponseDto result = progressService.updateWatchProgress(10L, dto, 1L);

            assertThat(result).isSameAs(responseDto);
            assertThat(um.getProgressList()).hasSize(1);
            WatchProgress created = (WatchProgress) um.getProgressList().getFirst();
            assertThat(created.getCurrentSeason()).isEqualTo(1);
            assertThat(created.getCurrentEpisode()).isEqualTo(5);
            assertThat(created.getTotalSeasons()).isEqualTo(2);
            assertThat(created.getTotalEpisodes()).isEqualTo(22);
            assertThat(created.getWatchedEpisodes()).isEqualTo(5);
        }

        @Test
        @DisplayName("calculates watched episodes across seasons")
        void calculatesWatchedAcrossSeasons() {
            UserMedia um = userMediaWithSeries(10L);
            WatchProgressRequestDto dto = new WatchProgressRequestDto(2, 6);

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(progressRepository.save(any(WatchProgress.class))).thenAnswer(inv -> inv.getArgument(0));
            when(calculatorRegistry.calculatePercent(any(WatchProgress.class))).thenReturn(0.73);

            progressService.updateWatchProgress(10L, dto, 1L);

            WatchProgress created = (WatchProgress) um.getProgressList().getFirst();
            assertThat(created.getWatchedEpisodes()).isEqualTo(16);
        }

        @Test
        @DisplayName("throws InvalidProgressValueException when episode exceeds season")
        void throwsWhenEpisodeExceedsSeason() {
            UserMedia um = userMediaWithSeries(10L);
            WatchProgressRequestDto dto = new WatchProgressRequestDto(1, 15);
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.updateWatchProgress(10L, dto, 1L))
                    .isInstanceOf(InvalidProgressValueException.class);
        }

        @Test
        @DisplayName("throws InvalidProgressValueException when season does not exist")
        void throwsWhenSeasonNotExists() {
            UserMedia um = userMediaWithSeries(10L);
            WatchProgressRequestDto dto = new WatchProgressRequestDto(3, 1);
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.updateWatchProgress(10L, dto, 1L))
                    .isInstanceOf(InvalidProgressValueException.class);
        }

        @Test
        @DisplayName("throws InvalidProgressValueException when season is less than 1")
        void throwsWhenSeasonLessThan1() {
            UserMedia um = userMediaWithSeries(10L);
            WatchProgressRequestDto dto = new WatchProgressRequestDto(0, 1);
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.updateWatchProgress(10L, dto, 1L))
                    .isInstanceOf(InvalidProgressValueException.class);
        }

        @Test
        @DisplayName("throws InvalidProgressValueException when episode is less than 1")
        void throwsWhenEpisodeLessThan1() {
            UserMedia um = userMediaWithSeries(10L);
            WatchProgressRequestDto dto = new WatchProgressRequestDto(1, 0);
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.updateWatchProgress(10L, dto, 1L))
                    .isInstanceOf(InvalidProgressValueException.class);
        }

        @Test
        @DisplayName("throws InvalidProgressTypeException when media is not watchable")
        void throwsWhenNotWatchable() {
            UserMedia um = userMediaWithBook(10L);
            WatchProgressRequestDto dto = new WatchProgressRequestDto(1, 1);
            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            assertThatThrownBy(() -> progressService.updateWatchProgress(10L, dto, 1L))
                    .isInstanceOf(InvalidProgressTypeException.class);
        }

    }

}