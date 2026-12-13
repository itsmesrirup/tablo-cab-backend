package com.dass.cabreservation.tablo_cab_backend.repository;

import com.dass.cabreservation.tablo_cab_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}