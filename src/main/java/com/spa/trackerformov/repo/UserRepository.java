package com.spa.trackerformov.repo;

import com.spa.trackerformov.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}