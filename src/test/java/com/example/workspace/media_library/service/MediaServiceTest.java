package com.example.workspace.media_library.service;

import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.media_library.exception.MediaTypeChangeException;
import com.example.workspace.media_library.mapper.MediaMapper;
import com.example.workspace.media_library.model.media.Book;
import com.example.workspace.media_library.model.media.Media;
import com.example.workspace.media_library.model.media.MediaType;
import com.example.workspace.media_library.model.media.Movie;
import com.example.workspace.media_library.model.media.dto.request.BookRequestDto;
import com.example.workspace.media_library.model.media.dto.request.MovieRequestDto;
import com.example.workspace.media_library.model.media.dto.response.MediaResponseDto;
import com.example.workspace.media_library.repository.MediaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MediaService")
class MediaServiceTest {

    @Mock MediaRepository mediaRepository;
    @Mock MediaMapper mediaMapper;
    @InjectMocks MediaService mediaService;

    private Book book(Long id, String title) {
        Book b = new Book();
        b.setId(id);
        b.setTitle(title);
        b.setType(MediaType.BOOK);
        b.setAuthor("Author");
        b.setIsbn("123");
        b.setPageCount(300);

        return b;
    }

    private Movie movie(Long id, String title) {
        Movie m = new Movie();
        m.setId(id);
        m.setTitle(title);
        m.setType(MediaType.MOVIE);
        m.setDurationMinutes(120);

        return m;
    }

    private void stubMapperToDto() {
        when(mediaMapper.toDto(any(Media.class))).thenAnswer(invocation -> {
            Media m = invocation.getArgument(0);

            if (m instanceof Book b) {
                return new com.example.workspace.media_library.model.media.dto.response.BookResponseDto(
                        b.getId(), b.getTitle(), b.getDescription(), b.getType(), b.getAuthor(), b.getIsbn(), b.getPageCount(), Instant.now()
                );
            } else if (m instanceof Movie mv) {
                return new com.example.workspace.media_library.model.media.dto.response.MovieResponseDto(
                        mv.getId(), mv.getTitle(), mv.getDescription(), mv.getType(), mv.getDurationMinutes(), Instant.now()
                );
            }

            return null;
        });
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("maps dto to entity, saves and returns dto")
        void mapsSavesAndReturnsDto() {
            BookRequestDto dto = new BookRequestDto("Title", "Desc", "Author", "123", 300);
            Book mapped = book(null, "Title");
            Book saved = book(1L, "Title");

            when(mediaMapper.toEntity(dto)).thenReturn(mapped);
            when(mediaRepository.save(mapped)).thenReturn(saved);
            stubMapperToDto();

            MediaResponseDto result = mediaService.create(dto);

            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.title()).isEqualTo("Title");
            verify(mediaMapper).toEntity(dto);
            verify(mediaRepository).save(mapped);
            verify(mediaMapper).toDto((Media) saved);
        }

    }

    @Nested
    @DisplayName("getById")
    class GetById {

        @Test
        @DisplayName("returns dto when media exists")
        void returnsDtoWhenExists() {
            Book media = book(1L, "Title");
            when(mediaRepository.findById(1L)).thenReturn(Optional.of(media));
            stubMapperToDto();

            MediaResponseDto result = mediaService.getById(1L);

            assertThat(result.id()).isEqualTo(1L);
            verify(mediaRepository).findById(1L);
            verify(mediaMapper).toDto((Media) media);
        }

        @Test
        @DisplayName("throws NotFoundException when media missing")
        void throwsWhenMissing() {
            when(mediaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> mediaService.getById(99L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

    @Nested
    @DisplayName("getAll")
    class GetAll {

        @Test
        @DisplayName("returns all media when type is null")
        void returnsAllWhenTypeNull() {
            Book b = book(1L, "Book");
            Movie m = movie(2L, "Movie");
            Page<Media> page = new PageImpl<>(List.of(b, m), PageRequest.of(0, 20), 2);
            when(mediaRepository.findAll(any(PageRequest.class))).thenReturn(page);
            stubMapperToDto();

            PageResponse<MediaResponseDto> result = mediaService.getAll(1, 20, null);

            assertThat(result.content()).hasSize(2);
            assertThat(result.totalElements()).isEqualTo(2);
            verify(mediaRepository).findAll(any(PageRequest.class));
        }

        @Test
        @DisplayName("filters by type when provided")
        void filtersByType() {
            Book b = book(1L, "Book");
            Page<Media> page = new PageImpl<>(List.of(b), PageRequest.of(0, 20), 1);
            when(mediaRepository.findAllByType(eq(MediaType.BOOK), any(PageRequest.class))).thenReturn(page);
            stubMapperToDto();

            PageResponse<MediaResponseDto> result = mediaService.getAll(1, 20, MediaType.BOOK);

            assertThat(result.content()).hasSize(1);
            verify(mediaRepository).findAllByType(eq(MediaType.BOOK), any(PageRequest.class));
            verify(mediaRepository, never()).findAll(any(PageRequest.class));
        }

    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("updates media when type matches")
        void updatesWhenTypeMatches() {
            Book existing = book(1L, "Old Title");
            BookRequestDto dto = new BookRequestDto("New Title", "Desc", "Author", "123", 300);
            Book updated = book(1L, "New Title");

            when(mediaRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(mediaMapper.toEntity(dto)).thenReturn(updated);
            when(mediaRepository.save(updated)).thenReturn(updated);
            stubMapperToDto();

            MediaResponseDto result = mediaService.update(1L, dto);

            assertThat(result.title()).isEqualTo("New Title");
            assertThat(updated.getId()).isEqualTo(1L);
            verify(mediaRepository).findById(1L);
            verify(mediaMapper).toEntity(dto);
            verify(mediaRepository).save(updated);
            verify(mediaMapper).toDto((Media) updated);
        }

        @Test
        @DisplayName("throws NotFoundException when media missing")
        void throwsWhenMissing() {
            BookRequestDto dto = new BookRequestDto("Title", "Desc", "Author", "123", 300);
            when(mediaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> mediaService.update(99L, dto))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        @DisplayName("throws MediaTypeChangeException when type differs")
        void throwsWhenTypeDiffers() {
            Book existing = book(1L, "Title");
            MovieRequestDto dto = new MovieRequestDto("Title", "Desc", 120);
            when(mediaRepository.findById(1L)).thenReturn(Optional.of(existing));

            assertThatThrownBy(() -> mediaService.update(1L, dto))
                    .isInstanceOf(MediaTypeChangeException.class);
        }

    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("deletes media when exists")
        void deletesWhenExists() {
            when(mediaRepository.existsById(1L)).thenReturn(true);
            doNothing().when(mediaRepository).deleteById(1L);

            mediaService.delete(1L);

            verify(mediaRepository).existsById(1L);
            verify(mediaRepository).deleteById(1L);
        }

        @Test
        @DisplayName("throws NotFoundException when media missing")
        void throwsWhenMissing() {
            when(mediaRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> mediaService.delete(99L))
                    .isInstanceOf(NotFoundException.class);

            verify(mediaRepository, never()).deleteById(any());
        }

    }

    @Nested
    @DisplayName("getByIdAsEntity")
    class GetByIdAsEntity {

        @Test
        @DisplayName("returns entity when exists")
        void returnsEntityWhenExists() {
            Book media = book(1L, "Title");
            when(mediaRepository.findById(1L)).thenReturn(Optional.of(media));

            Media result = mediaService.getByIdAsEntity(1L);

            assertThat(result).isSameAs(media);
        }

        @Test
        @DisplayName("throws NotFoundException when missing")
        void throwsWhenMissing() {
            when(mediaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> mediaService.getByIdAsEntity(99L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

}