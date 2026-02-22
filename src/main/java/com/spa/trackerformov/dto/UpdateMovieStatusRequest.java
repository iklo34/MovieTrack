package com.spa.trackerformov.dto;

import com.spa.trackerformov.entity.MovieStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class UpdateMovieStatusRequest {
    private MovieStatus status;

    @Min(value = 1, message = "Rating must be between 1 and 10")
    @Max(value = 10, message = "Rating must be between 1 and 10")
    private Short rating;
}