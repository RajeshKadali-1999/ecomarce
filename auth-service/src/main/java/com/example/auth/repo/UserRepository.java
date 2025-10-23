package com.example.auth.repo;

import com.example.auth.domain.AppUser;
import com.example.auth.domain.UserEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);



}

