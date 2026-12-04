package com.example.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.model.MyUser;

public interface MyUserRepository extends JpaRepository<MyUser, Long> {

    Optional<MyUser> findByEmail(String email);

    boolean existsByEmail(String email);

    /**
     * Returns all users awaiting admin approval.
     *
     * <p>The role is hard-coded to ROLE_TEMP_USER inside the query rather
     * than passed as a parameter. A parameterized version like
     * {@code findAllByRole(String role)} would be too easy to misuse —
     * a caller could pass ROLE_ADMIN and get unexpected results.
     */
    @Query("SELECT u FROM MyUser u WHERE u.role = 'ROLE_TEMP_USER' ORDER BY u.id")
    List<MyUser> findPendingUsers();
}