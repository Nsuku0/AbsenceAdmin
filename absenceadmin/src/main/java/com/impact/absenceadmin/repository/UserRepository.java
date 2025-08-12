package com.impact.absenceadmin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.impact.absenceadmin.model.User;

/*
 * Repository interface for managing User entities.
 * Provides methods to find users by username.
 * This interface extends JpaRepository to provide CRUD operations for User entities.
 * It includes a method to find a user by their username, which is typically used for authentication
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
