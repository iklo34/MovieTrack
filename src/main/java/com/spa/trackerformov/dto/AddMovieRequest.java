package com.spa.trackerformov.dto;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddMovieRequest {
    @NotNull(message = "tmdbId is required")
    private Integer tmdbId;
}

