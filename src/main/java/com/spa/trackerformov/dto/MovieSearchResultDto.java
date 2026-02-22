package com.spa.trackerformov.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MovieSearchResultDto {
    private Integer tmdbId;
    private String title;
    private Integer releaseYear;
    private String posterUrl;
    private String overview;
    private Double rating;
}