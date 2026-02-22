package com.spa.trackerformov.service;

import com.spa.trackerformov.config.TmdbProperties;
import com.spa.trackerformov.dto.MovieSearchResultDto;
import com.spa.trackerformov.dto.tmdb.TmdbMovieDto;
import com.spa.trackerformov.dto.tmdb.TmdbMovieResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TmdbClientService {

    private final WebClient tmdbWebClient;
    private final TmdbProperties tmdbProperties;

    public List<MovieSearchResultDto> searchMovies(String query) {
        log.info("Searching TMDB for: '{}'", query);

        try {
            TmdbMovieResponse response = tmdbWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/movie")
                            .queryParam("query", query)
                            .queryParam("language", "en-US")
                            .queryParam("page", 1)
                            .build())
                    .retrieve()
                    .bodyToMono(TmdbMovieResponse.class)

                    .block();

            if (response == null || response.getResults() == null) {
                return Collections.emptyList();
            }

            return response.getResults().stream()
                    .map(this::toSearchResultDto)
                    .toList();

        } catch (WebClientResponseException e) {
            log.error("TMDB API error: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("TMDB API request failed: " + e.getStatusCode());

        } catch (Exception e) {
            log.error("Unexpected error calling TMDB", e);
            throw new RuntimeException("Failed to reach TMDB API");
        }
    }

    public Optional<MovieSearchResultDto> getMovieById(Integer tmdbId) {
        log.info("Fetching TMDB movie details for id={}", tmdbId);

        try {
            TmdbMovieDto movie = tmdbWebClient.get()
                    .uri("/movie/{id}", tmdbId)
                    .retrieve()
                    .bodyToMono(TmdbMovieDto.class)
                    .block();

            return Optional.ofNullable(movie).map(this::toSearchResultDto);

        } catch (WebClientResponseException.NotFound e) {
            log.warn("Movie with tmdbId={} not found in TMDB", tmdbId);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error fetching movie from TMDB, id={}", tmdbId, e);
            throw new RuntimeException("Failed to fetch movie from TMDB");
        }
    }

    private MovieSearchResultDto toSearchResultDto(TmdbMovieDto dto) {
        return MovieSearchResultDto.builder()
                .tmdbId(dto.getId())
                .title(dto.getTitle())
                .releaseYear(parseYear(dto.getReleaseDate()))
                .posterUrl(buildPosterUrl(dto.getPosterPath()))
                .overview(dto.getOverview())
                .rating(dto.getVoteAverage())
                .build();
    }
    private Integer parseYear(String releaseDate) {
        if (releaseDate == null || releaseDate.isBlank()) return null;
        try {
            return Integer.parseInt(releaseDate.substring(0, 4));
        } catch (Exception e) {
            return null;
        }
    }
    private String buildPosterUrl(String posterPath) {
        if (posterPath == null || posterPath.isBlank()) return null;
        return tmdbProperties.getImageBaseUrl() + posterPath;
    }
}