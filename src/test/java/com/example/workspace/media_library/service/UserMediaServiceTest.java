package com.example.workspace.media_library.service;

import com.example.workspace.auth.model.Role;
import com.example.workspace.auth.model.User;
import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.media_library.exception.MediaAlreadyInLibraryException;
import com.example.workspace.media_library.mapper.UserMediaMapper;
import com.example.workspace.media_library.model.media.Book;
import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.media.MediaStatus;
import com.example.workspace.media_library.model.media.MediaType;
import com.example.workspace.media_library.model.media.UserMedia;
import com.example.workspace.media_library.model.media.dto.request.UserMediaRequestDto;
import com.example.workspace.media_library.model.media.dto.response.UserMediaResponseDto;
import com.example.workspace.media_library.repository.UserMediaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserMediaService")
class UserMediaServiceTest {

    @Mock UserMediaRepository userMediaRepository;
    @Mock MediaService mediaService;
    @Mock UserMediaMapper userMediaMapper;
    @InjectMocks UserMediaService userMediaService;

    private User user(Long id) {
        return new User(id, "alice", "hash", Role.USER);
    }

    private Book media(Long id) {
        Book b = new Book();
        b.setId(id);
        b.setTitle("Book");
        b.setType(MediaType.BOOK);

        return b;
    }

    private UserMedia userMedia(Long id, User user, Media media) {
        UserMedia um = new UserMedia();
        um.setId(id);
        um.setUser(user);
        um.setMedia(media);
        um.setStatus(MediaStatus.IN_PROGRESS);
        um.setRating(8);
        um.setFavorite(true);

        return um;
    }

    @Nested
    @DisplayName("addToLibrary")
    class AddToLibrary {

        @Test
        @DisplayName("adds media to library when not exists")
        void addsWhenNotExists() {
            User user = user(1L);
            Media media = media(5L);
            UserMediaRequestDto dto = new UserMediaRequestDto(5L, MediaStatus.IN_PROGRESS, 8, true);
            UserMedia saved = userMedia(10L, user, media);
            UserMediaResponseDto responseDto = new UserMediaResponseDto(
                    10L, 5L, "Book", MediaType.BOOK, MediaStatus.IN_PROGRESS, 8, true, null
            );

            when(userMediaRepository.existsByUserIdAndMediaId(1L, 5L)).thenReturn(false);
            when(mediaService.getByIdAsEntity(5L)).thenReturn(media);
            when(userMediaRepository.save(any(UserMedia.class))).thenReturn(saved);
            when(userMediaMapper.toDto(saved)).thenReturn(responseDto);

            UserMediaResponseDto result = userMediaService.addToLibrary(dto, user);

            assertThat(result.id()).isEqualTo(10L);
            assertThat(result.mediaId()).isEqualTo(5L);
            assertThat(result.status()).isEqualTo(MediaStatus.IN_PROGRESS);

            ArgumentCaptor<UserMedia> captor = ArgumentCaptor.forClass(UserMedia.class);
            verify(userMediaRepository).save(captor.capture());
            UserMedia captured = captor.getValue();
            assertThat(captured.getUser()).isSameAs(user);
            assertThat(captured.getMedia()).isSameAs(media);
            assertThat(captured.getStatus()).isEqualTo(MediaStatus.IN_PROGRESS);
            assertThat(captured.getRating()).isEqualTo(8);
            assertThat(captured.isFavorite()).isTrue();
        }

        @Test
        @DisplayName("throws MediaAlreadyInLibraryException when already exists")
        void throwsWhenAlreadyExists() {
            User user = user(1L);
            UserMediaRequestDto dto = new UserMediaRequestDto(5L, MediaStatus.IN_PROGRESS, 8, true);
            when(userMediaRepository.existsByUserIdAndMediaId(1L, 5L)).thenReturn(true);

            assertThatThrownBy(() -> userMediaService.addToLibrary(dto, user))
                    .isInstanceOf(MediaAlreadyInLibraryException.class);

            verify(mediaService, never()).getByIdAsEntity(any());
            verify(userMediaRepository, never()).save(any());
        }

        @Test
        @DisplayName("sets favorite to false when null")
        void setsFavoriteFalseWhenNull() {
            User user = user(1L);
            Media media = media(5L);
            UserMediaRequestDto dto = new UserMediaRequestDto(5L, MediaStatus.PLANNED, null, null);
            UserMedia saved = userMedia(10L, user, media);
            saved.setStatus(MediaStatus.PLANNED);
            saved.setRating(null);
            saved.setFavorite(false);

            when(userMediaRepository.existsByUserIdAndMediaId(1L, 5L)).thenReturn(false);
            when(mediaService.getByIdAsEntity(5L)).thenReturn(media);
            when(userMediaRepository.save(any(UserMedia.class))).thenReturn(saved);

            userMediaService.addToLibrary(dto, user);

            ArgumentCaptor<UserMedia> captor = ArgumentCaptor.forClass(UserMedia.class);
            verify(userMediaRepository).save(captor.capture());
            assertThat(captor.getValue().isFavorite()).isFalse();
        }

    }

    @Nested
    @DisplayName("getUserMedia")
    class GetUserMedia {

        @Test
        @DisplayName("returns paged user media")
        void returnsPaged() {
            User user = user(1L);
            Media media = media(5L);
            UserMedia um = userMedia(10L, user, media);
            Page<UserMedia> page = new PageImpl<>(List.of(um), PageRequest.of(0, 20), 1);
            UserMediaResponseDto dto = new UserMediaResponseDto(
                    10L, 5L, "Book", MediaType.BOOK, MediaStatus.IN_PROGRESS, 8, true, null
            );

            when(userMediaRepository.findAllByUserId(eq(1L), any(PageRequest.class))).thenReturn(page);
            when(userMediaMapper.toDto(um)).thenReturn(dto);

            PageResponse<UserMediaResponseDto> result = userMediaService.getUserMedia(1L, 1, 20);

            assertThat(result.content()).hasSize(1);
            assertThat(result.totalElements()).isEqualTo(1);
        }

    }

    @Nested
    @DisplayName("getUserMediaById")
    class GetUserMediaById {

        @Test
        @DisplayName("returns dto when exists and owned")
        void returnsDtoWhenOwned() {
            User user = user(1L);
            Media media = media(5L);
            UserMedia um = userMedia(10L, user, media);
            UserMediaResponseDto dto = new UserMediaResponseDto(
                    10L, 5L, "Book", MediaType.BOOK, MediaStatus.IN_PROGRESS, 8, true, null
            );

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(userMediaMapper.toDto(um)).thenReturn(dto);

            UserMediaResponseDto result = userMediaService.getUserMediaById(10L, 1L);

            assertThat(result.id()).isEqualTo(10L);
            verify(userMediaRepository).findByIdAndUserId(10L, 1L);
        }

        @Test
        @DisplayName("throws NotFoundException when missing")
        void throwsWhenMissing() {
            when(userMediaRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userMediaService.getUserMediaById(99L, 1L))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        @DisplayName("throws NotFoundException when not owned")
        void throwsWhenNotOwned() {
            when(userMediaRepository.findByIdAndUserId(10L, 99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userMediaService.getUserMediaById(10L, 99L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

    @Nested
    @DisplayName("updateUserMedia")
    class UpdateUserMedia {

        @Test
        @DisplayName("updates status, rating and favorite")
        void updatesFields() {
            User user = user(1L);
            Media media = media(5L);
            UserMedia um = userMedia(10L, user, media);
            UserMediaRequestDto dto = new UserMediaRequestDto(5L, MediaStatus.COMPLETED, 10, false);
            UserMediaResponseDto responseDto = new UserMediaResponseDto(
                    10L, 5L, "Book", MediaType.BOOK, MediaStatus.COMPLETED, 10, false, null
            );

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            when(userMediaMapper.toDto(um)).thenReturn(responseDto);

            UserMediaResponseDto result = userMediaService.updateUserMedia(10L, dto, 1L);

            assertThat(result.status()).isEqualTo(MediaStatus.COMPLETED);
            assertThat(um.getStatus()).isEqualTo(MediaStatus.COMPLETED);
            assertThat(um.getRating()).isEqualTo(10);
            assertThat(um.isFavorite()).isFalse();
        }

        @Test
        @DisplayName("keeps rating when null")
        void keepsRatingWhenNull() {
            User user = user(1L);
            Media media = media(5L);
            UserMedia um = userMedia(10L, user, media);
            UserMediaRequestDto dto = new UserMediaRequestDto(5L, MediaStatus.DROPPED, null, null);

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));

            userMediaService.updateUserMedia(10L, dto, 1L);

            assertThat(um.getRating()).isEqualTo(8);
            assertThat(um.isFavorite()).isTrue();
        }

        @Test
        @DisplayName("throws NotFoundException when missing")
        void throwsWhenMissing() {
            UserMediaRequestDto dto = new UserMediaRequestDto(5L, MediaStatus.COMPLETED, 10, true);
            when(userMediaRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userMediaService.updateUserMedia(99L, dto, 1L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

    @Nested
    @DisplayName("removeFromLibrary")
    class RemoveFromLibrary {

        @Test
        @DisplayName("removes when exists and owned")
        void removesWhenOwned() {
            User user = user(1L);
            Media media = media(5L);
            UserMedia um = userMedia(10L, user, media);

            when(userMediaRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(um));
            doNothing().when(userMediaRepository).delete(um);

            userMediaService.removeFromLibrary(10L, 1L);

            verify(userMediaRepository).findByIdAndUserId(10L, 1L);
            verify(userMediaRepository).delete(um);
        }

        @Test
        @DisplayName("throws NotFoundException when missing")
        void throwsWhenMissing() {
            when(userMediaRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userMediaService.removeFromLibrary(99L, 1L))
                    .isInstanceOf(NotFoundException.class);

            verify(userMediaRepository, never()).delete(any());
        }

    }

}