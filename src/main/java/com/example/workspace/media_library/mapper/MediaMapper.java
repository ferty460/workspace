package com.example.workspace.media_library.mapper;

import com.example.workspace.media_library.model.media.*;
import com.example.workspace.media_library.model.media.dto.request.*;
import com.example.workspace.media_library.model.media.dto.response.*;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MediaMapper {

    default MediaResponseDto toDto(Media media) {
        if (media instanceof Book b) return toDto(b);
        if (media instanceof Movie m) return toDto(m);
        if (media instanceof Series s) return toDto(s);
        if (media instanceof Cartoon c) return toDto(c);
        if (media instanceof Anime a) return toDto(a);
        if (media instanceof Game g) return toDto(g);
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
    default void mapSeasonsToWatchable(@MappingTarget Media media, MediaRequestDto dto) {
        if (!(media instanceof WatchableMedia watchable)) return;

        List<SeasonRequestDto> seasonDtos = switch (dto) {
            case SeriesRequestDto s -> s.seasons();
            case AnimeRequestDto a -> a.seasons();
            case CartoonRequestDto c -> c.seasons();
            default -> null;
        };
        if (seasonDtos == null) return;

        List<Season> seasons = seasonDtos.stream()
                .map(s -> {
                    Season season = new Season();
                    season.setSeasonNumber(s.seasonNumber());
                    season.setEpisodeCount(s.episodeCount());
                    season.setMedia(media);
                    return season;
                })
                .toList();

        watchable.getSeasons().clear();
        watchable.getSeasons().addAll(seasons);
    }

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