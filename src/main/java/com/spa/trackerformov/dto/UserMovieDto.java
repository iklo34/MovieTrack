package com.spa.trackerformov.dto;

import com.spa.trackerformov.entity.MovieStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserMovieDto {
    private Long userMovieId;
    private Integer tmdbId;
    private String title;
    private Integer releaseYear;
    private String posterUrl;
    private MovieStatus status;
    private Short rating;
    private LocalDateTime addedAt;
}