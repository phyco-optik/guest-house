package com.guesthouse.backend.repository;

import com.guesthouse.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository layer for interacting with User table.
 * Spring Data JPA automatically provides CRUD methods.
 */
@Repository
// Add these if you need them:
public interface UserRepository extends JpaRepository<User, Long> {

    // Basic methods (from above)
    Optional<User> findByPhoneNumber(String phoneNumber);
    boolean existsByPhoneNumber(String phoneNumber);

    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    Optional<User> findByEmailOrPhoneNumber(String email, String phoneNumber);

    // Find users by role
    List<User> findByRole(String role);

    // Find users by name containing (case-sensitive)
    List<User> findByFullNameContaining(String name);

    // Find users by name ignoring case
    List<User> findByFullNameIgnoreCase(String fullName);

    List<User> findByEmailContainingIgnoreCase(String email);

    // Check if user exists by ID
    boolean existsById(Long id);

    // Count users by role
    long countByRole(String role);

    /**
     * Custom update for last login to avoid loading entire entity
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :lastLoginAt WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") Long userId, @Param("lastLoginAt") LocalDateTime lastLoginAt);

    /**
     * Find all users with pagination and ordering
     */
    Page<User> findAllByOrderByCreatedAtDesc(Pageable pageable);

     /**
        * Advanced filtering by multiple criteria
     */
    @Query("SELECT u FROM User u WHERE " +
            "(:keyword IS NULL OR LOWER(u.fullName) LIKE LOWER(:keyword) OR LOWER(u.email) LIKE LOWER(:keyword)) AND " +
            "(:role IS NULL OR u.role = :role) AND " +
            "(:active IS NULL OR u.active = :active) " +
            "ORDER BY u.fullName")
    List<User> findUsersByCriteria(@Param("keyword") String keyword,
                                   @Param("role") User.UserRole role,
                                   @Param("active") Boolean active);

    // Alternative if you want to keep the derived query method:
    List<User> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String fullName, String email);
}