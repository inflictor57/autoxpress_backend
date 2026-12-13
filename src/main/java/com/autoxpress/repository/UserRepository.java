package com.autoxpress.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autoxpress.entity.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Integer> {

    // Spring writes the SQL from the method name: SELECT ... FROM users WHERE username = ?
    Optional<UserEntity> findByUsername(String username);

    // The user with the smallest user_id
    Optional<UserEntity> findFirstByOrderByUserIdAsc();
}
