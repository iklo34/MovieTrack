package com.spa.trackerformov.service;

import com.spa.trackerformov.config.TmdbProperties;
import com.spa.trackerformov.dto.*;
import com.spa.trackerformov.entity.*;
import com.spa.trackerformov.exception.DuplicateMovieException;
import com.spa.trackerformov.exception.ResourceNotFoundException;
import com.spa.trackerformov.repo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieTrackerService {

    private final TmdbClientService tmdbClientService;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final UserMovieRepository userMovieRepository;
    private final TmdbProperties tmdbProperties;


    public List<MovieSearchResultDto> searchMovies(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be empty");
        }
        return tmdbClientService.searchMovies(query.trim());
    }


    @Transactional
    public UserMovieDto addMovieToBacklog(Long userId, AddMovieRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Movie movie = movieRepository.findByTmdbId(request.getTmdbId())
                .orElseGet(() -> fetchAndSaveMovie(request.getTmdbId()));


        if (userMovieRepository.existsByUserIdAndMovieId(userId, movie.getId())) {
            throw new DuplicateMovieException(
                    "Movie '%s' is already in your backlog".formatted(movie.getTitle()));
        }



        UserMovie userMovie = UserMovie.builder()
                .user(user)
                .movie(movie)
                .status(MovieStatus.PLANNED)
                .build();

        userMovieRepository.save(userMovie);
        log.info("User {} added movie '{}' to backlog", userId, movie.getTitle());

        return toUserMovieDto(userMovie);
    }


    @Transactional
    public UserMovieDto updateMovieStatus(Long userId, Long userMovieId, UpdateMovieStatusRequest request) {
        UserMovie userMovie = userMovieRepository.findById(userMovieId)
                .orElseThrow(() -> new ResourceNotFoundException("Backlog entry not found: " + userMovieId));


        if (!userMovie.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Backlog entry not found: " + userMovieId);
        }
        if (request.getStatus() != null) {
            userMovie.setStatus(request.getStatus());
        }
        if (request.getRating() != null) {
            userMovie.setRating(request.getRating());
        }



        log.info("User {} updated entry {} -> status={}, rating={}",
                userId, userMovieId, userMovie.getStatus(), userMovie.getRating());

        return toUserMovieDto(userMovie);
    }


    @Transactional(readOnly = true)
    public List<UserMovieDto> getBacklog(Long userId, Optional<MovieStatus> statusFilter) {
        List<UserMovie> entries = statusFilter
                .map(status -> userMovieRepository.findAllByUserIdAndStatus(userId, status))
                .orElseGet(() -> userMovieRepository.findAllByUserId(userId));

        return entries.stream()
                .map(this::toUserMovieDto)
                .toList();
    }


    @Transactional
    public void removeFromBacklog(Long userId, Long userMovieId) {
        UserMovie userMovie = userMovieRepository.findById(userMovieId)
                .orElseThrow(() -> new ResourceNotFoundException("Backlog entry not found: " + userMovieId));

        if (!userMovie.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Backlog entry not found: " + userMovieId);
        }

        userMovieRepository.delete(userMovie);
        log.info("User {} removed entry {} from backlog", userId, userMovieId);
    }


    private Movie fetchAndSaveMovie(Integer tmdbId) {
        MovieSearchResultDto tmdbMovie = tmdbClientService.getMovieById(tmdbId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movie with TMDB id %d not found".formatted(tmdbId)));

        Movie movie = Movie.builder()
                .tmdbId(tmdbMovie.getTmdbId())
                .title(tmdbMovie.getTitle())
                .releaseYear(tmdbMovie.getReleaseYear() != null
                        ? tmdbMovie.getReleaseYear().shortValue() : null)
                .posterPath(tmdbMovie.getPosterUrl())
                .overview(tmdbMovie.getOverview())
                .build();

        return movieRepository.save(movie);
    }

    private UserMovieDto toUserMovieDto(UserMovie um) {
        Movie movie = um.getMovie();
        return UserMovieDto.builder()
                .userMovieId(um.getId())
                .tmdbId(movie.getTmdbId())
                .title(movie.getTitle())
                .releaseYear(movie.getReleaseYear() != null
                        ? movie.getReleaseYear().intValue() : null)
                .posterUrl(movie.getPosterPath())
                .status(um.getStatus())
                .rating(um.getRating())
                .addedAt(um.getCreatedAt())
                .build();
    }
}