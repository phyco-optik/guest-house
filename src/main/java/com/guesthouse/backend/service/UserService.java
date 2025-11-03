package com.guesthouse.backend.service;  // ← FIXED PACKAGE

import com.guesthouse.backend.model.request.UserRegistrationRequest;  // ← FIXED IMPORT
import com.guesthouse.backend.model.request.UserUpdateRequest;  // ← FIXED IMPORT
import com.guesthouse.backend.model.request.UserLoginRequest;  // ← ADDED IMPORT
import com.guesthouse.backend.model.response.UserResponse;  // ← FIXED IMPORT
import com.guesthouse.backend.exception.ResourceNotFoundException;  // ← ADDED IMPORT
import com.guesthouse.backend.exception.BusinessValidationException;
import com.guesthouse.backend.exception.DatabaseException;
import com.guesthouse.backend.exception.DuplicateResourceException;
import com.guesthouse.backend.entity.User;  // ← FIXED IMPORT
import com.guesthouse.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private static final String[] COMMON_PASSWORDS = {
            "password", "123456", "12345678", "123456789", "qwerty",
            "abc123", "password1", "12345", "1234567", "1234567890",
            "admin", "welcome", "monkey", "letmein", "master"
    };

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        log.info("Attempting to register user with email: {}", request.getEmail());

        validateRegistrationRequest(request);

        String normalizedEmail = request.getNormalizedEmail();
        String normalizedPhone = request.getNormalizedPhoneNumber();

        validateUserUniqueness(normalizedEmail, normalizedPhone);

        try {
            User user = createUserFromRequest(request);
            User savedUser = userRepository.save(user);

            request.clearSensitiveData();

            log.info("User registered successfully with ID: {}", savedUser.getId());
            return convertToUserResponse(savedUser);

        } catch (Exception e) {
            request.clearSensitiveData();
            log.error("User registration failed for email: {}. Error: {}", request.getEmail(), e.getMessage(), e);
            throw new DatabaseException("Registration failed. Please try again.", e);
        }
    }

    /**
     * Authenticate user using email
     */
    public Optional<UserResponse> authenticateUser(UserLoginRequest request) {
        log.debug("Authentication attempt for email: {}", request.getEmail());

        String normalizedEmail = request.getEmail().toLowerCase().trim();

        return userRepository.findByEmail(normalizedEmail)
                .filter(user -> validateUserForAuthentication(user, request.getPassword(), "email: " + normalizedEmail))
                .map(this::convertToUserResponse);
    }

    /**
     * Authenticate user using either email or phone number
     */
    public Optional<UserResponse> authenticateWithEmailOrPhone(String identifier, String password) {
        log.debug("Flexible authentication attempt for identifier: {}", identifier);

        String normalizedIdentifier = identifier.toLowerCase().trim();

        // Try email first, then phone number
        Optional<User> userOptional = userRepository.findByEmail(normalizedIdentifier);
        if (userOptional.isEmpty()) {
            userOptional = userRepository.findByPhoneNumber(normalizedIdentifier);
        }

        return userOptional
                .filter(user -> validateUserForAuthentication(user, password, "identifier: " + normalizedIdentifier))
                .map(this::convertToUserResponse);
    }

    /**
     * Get user by ID with caching
     */
    @Cacheable(value = "users", key = "#id")
    public UserResponse getUserById(Long id) {
        log.debug("Fetching user by ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        return convertToUserResponse(user);
    }

    /**
     * Get user by email with caching
     */
    @Cacheable(value = "users", key = "#email")
    public UserResponse getUserByEmail(String email) {
        log.debug("Fetching user by email: {}", email);

        String normalizedEmail = email.toLowerCase().trim();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        return convertToUserResponse(user);
    }

    /**
     * Update user profile
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "users", key = "#id"),
            @CacheEvict(value = "users", key = "#result.email", condition = "#result != null")
    })
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        log.info("Updating user profile for ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        validatePhoneNumberUniqueness(user, request.getPhoneNumber());
        updateUserFromRequest(user, request);

        User updatedUser = userRepository.save(user);

        log.info("User profile updated successfully for ID: {}", id);
        return convertToUserResponse(updatedUser);
    }

    /**
     * Deactivate user account (soft delete)
     */
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void deactivateUser(Long id) {
        log.info("Deactivating user account with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (!user.isActive()) {
            log.warn("User account with ID: {} is already deactivated", id);
            return;
        }

        user.setActive(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("User account deactivated for ID: {}", id);
    }

    /**
     * Get all users with pagination
     */
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        log.debug("Fetching all users with pagination: {}", pageable);

        return userRepository.findAll(pageable)
                .map(this::convertToUserResponse);
    }

    /**
     * Search users by name or email
     */
    public List<UserResponse> searchUsers(String keyword) {
        log.debug("Searching users with keyword: {}", keyword);

        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }

        String searchTerm = keyword.trim();
        return userRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(searchTerm, searchTerm)
                .stream()
                .map(this::convertToUserResponse)
                .toList();
    }

    /**
     * Check if email is available for registration
     */
    public boolean isEmailAvailable(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String normalizedEmail = email.toLowerCase().trim();
        return !userRepository.existsByEmail(normalizedEmail);
    }

    /**
     * Check if phone number is available for registration
     */
    public boolean isPhoneNumberAvailable(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        String normalizedPhone = phoneNumber.replaceAll("\\s+", "");
        return !userRepository.existsByPhoneNumber(normalizedPhone);
    }

    /**
     * Comprehensive availability check
     */
    public Map<String, Boolean> checkAvailability(String email, String phoneNumber) {
        Map<String, Boolean> availability = new HashMap<>();
        availability.put("emailAvailable", isEmailAvailable(email));
        availability.put("phoneNumberAvailable", isPhoneNumberAvailable(phoneNumber));
        return availability;
    }

    // ============ PRIVATE HELPER METHODS ============

    private void validateRegistrationRequest(UserRegistrationRequest request) {
        if (!request.isPasswordConfirmed()) {
            throw new BusinessValidationException("Password and confirmation do not match", "PASSWORD_MISMATCH");
        }
    }

    private void validateUserUniqueness(String email, String phoneNumber) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User", "email", email);
        }
        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateResourceException("User", "phone number", phoneNumber);
        }
    }

    private void validatePhoneNumberUniqueness(User existingUser, String newPhoneNumber) {
        if (!existingUser.getPhoneNumber().equals(newPhoneNumber) &&
                userRepository.existsByPhoneNumber(newPhoneNumber)) {
            throw new DuplicateResourceException("Phone number already registered: " + newPhoneNumber);
        }
    }

    private boolean validateUserForAuthentication(User user, String password, String identifier) {
        if (!user.isActive()) {
            log.warn("Authentication failed - user account is deactivated: {}", identifier);
            return false;
        }

        boolean authenticated = verifyPassword(password, user.getPassword());
        if (authenticated) {
            updateLastLogin(user);
            log.info("User authenticated successfully: {}", user.getEmail());
        } else {
            log.warn("Authentication failed for: {}", identifier);
        }
        return authenticated;
    }

    private User createUserFromRequest(UserRegistrationRequest request) {
        return User.builder()
                .fullName(request.getFullName().trim())
                .email(request.getNormalizedEmail())
                .phoneNumber(request.getNormalizedPhoneNumber())
                .password(encodePassword(request.getPassword()))
                .role(User.UserRole.CUSTOMER)
                .emailVerified(false)
                .active(true)
                .build();
    }

    private void updateUserFromRequest(User user, UserUpdateRequest request) {
        user.setFullName(request.getFullName().trim());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setUpdatedAt(LocalDateTime.now());
    }

    private void updateLastLogin(User user) {
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user); // Simple save for now
    }

    private String encodePassword(String plainPassword)  {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new BusinessValidationException("Password cannot be empty", "EMPTY_PASSWORD");
        }

        validatePasswordStrength(plainPassword);

        // DEBUG: Check what's being encoded
        log.debug("Encoding password: {}", plainPassword.substring(0, Math.min(3, plainPassword.length())) + "...");

        String encodedPassword = passwordEncoder.encode(plainPassword);

        // DEBUG: Check the encoded result
        log.debug("Encoded password: {}", encodedPassword);
        log.debug("Encoded password length: {}", encodedPassword.length());
        log.debug("Looks like BCrypt: {}", encodedPassword.startsWith("$2a$"));

        clearPasswordFromMemory(plainPassword);

        return encodedPassword;
    }

    private boolean verifyPassword(String plainPassword, String encodedPassword) {
        boolean matches = passwordEncoder.matches(plainPassword, encodedPassword);

        // Security: Clear plain password from memory
        clearPasswordFromMemory(plainPassword);

        return matches;
    }

    private void clearPasswordFromMemory(String password) {
        if (password != null) {
            char[] passwordChars = password.toCharArray();
            Arrays.fill(passwordChars, '\0');
        }
    }

    private void validatePasswordStrength(String password) {
        if (Arrays.stream(COMMON_PASSWORDS).anyMatch(common -> common.equalsIgnoreCase(password))) {
            throw new BusinessValidationException(
                    "Password is too common. Please choose a stronger password.",
                    "WEAK_PASSWORD"
            );
        }

        // Additional strength checks
        if (password.length() < 8) {
            throw new BusinessValidationException(
                    "Password must be at least 8 characters long.",
                    "PASSWORD_TOO_SHORT"
            );
        }
    }

    private UserResponse convertToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole().name())
                .emailVerified(user.isEmailVerified())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}