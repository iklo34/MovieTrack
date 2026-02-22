package com.spa.trackerformov.repo;

import com.spa.trackerformov.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UserMovieRepository extends JpaRepository<UserMovie, Long> {

    @Query("SELECT um FROM UserMovie um JOIN FETCH um.movie WHERE um.user.id = :userId")
    List<UserMovie> findAllByUserId(@Param("userId") Long userId);
    //беклога статусов
    @Query("SELECT um FROM UserMovie um JOIN FETCH um.movie WHERE um.user.id = :userId AND um.status = :status")
    List<UserMovie> findAllByUserIdAndStatus(@Param("userId") Long userId, @Param("status") MovieStatus status);

    Optional<UserMovie> findByUserIdAndMovieId(Long userId, Long movieId);

    boolean existsByUserIdAndMovieId(Long userId, Long movieId);
}