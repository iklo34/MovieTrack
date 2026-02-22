package com.spa.trackerformov.repo;
import com.spa.trackerformov.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;


public interface MovieRepository extends JpaRepository<Movie, Long> {
    Optional<Movie> findByTmdbId(Integer tmdbId);
}