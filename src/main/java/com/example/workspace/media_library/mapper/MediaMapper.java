package com.example.workspace.media_library.mapper;

import com.example.workspace.media_library.model.media.*;
import com.example.workspace.media_library.model.media.dto.request.*;
import com.example.workspace.media_library.model.media.dto.response.*;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MediaMapper {

    default MediaResponseDto toDto(Media media) {
        if (media instanceof Book book) return toDto(book);
        if (media instanceof Movie movie) return toDto(movie);
        if (media instanceof Series series) return toDto(series);
        if (media instanceof Cartoon cartoon) return toDto(cartoon);
        if (media instanceof Anime anime) return toDto(anime);
        if (media instanceof Game game) return toDto(game);
        throw new IllegalArgumentException("Unknown media type: " + media.getClass());
    }

    BookResponseDto toDto(Book book);
    MovieResponseDto toDto(Movie movie);
    SeriesResponseDto toDto(Series series);
    CartoonResponseDto toDto(Cartoon cartoon);
    AnimeResponseDto toDto(Anime anime);
    GameResponseDto toDto(Game game);

    default Media toEntity(MediaRequestDto dto) {
        return switch (dto) {
            case BookRequestDto b -> toBook(b);
            case MovieRequestDto m -> toMovie(m);
            case SeriesRequestDto s -> toSeries(s);
            case CartoonRequestDto c -> toCartoon(c);
            case AnimeRequestDto a -> toAnime(a);
            case GameRequestDto g -> toGame(g);
        };
    }

    Book toBook(BookRequestDto dto);
    Movie toMovie(MovieRequestDto dto);
    Series toSeries(SeriesRequestDto dto);
    Cartoon toCartoon(CartoonRequestDto dto);
    Anime toAnime(AnimeRequestDto dto);
    Game toGame(GameRequestDto dto);

    @AfterMapping
    default void setTypeFromDiscriminator(@MappingTarget Media media) {
        if (media instanceof Book) media.setType(MediaType.BOOK);
        else if (media instanceof Movie) media.setType(MediaType.MOVIE);
        else if (media instanceof Series) media.setType(MediaType.SERIES);
        else if (media instanceof Cartoon) media.setType(MediaType.CARTOON);
        else if (media instanceof Anime) media.setType(MediaType.ANIME);
        else if (media instanceof Game) media.setType(MediaType.GAME);
    }

}