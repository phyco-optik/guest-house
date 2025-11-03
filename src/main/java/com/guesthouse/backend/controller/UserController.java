package com.guesthouse.backend.controller;

import com.guesthouse.backend.exception.BusinessValidationException;
import com.guesthouse.backend.exception.DuplicateResourceException;
import com.guesthouse.backend.model.request.AvailabilityCheckRequest;
import com.guesthouse.backend.model.request.FlexibleLoginRequest;
import com.guesthouse.backend.model.request.UserRegistrationRequest;
import com.guesthouse.backend.model.response.ApiResponse;
import com.guesthouse.backend.model.response.UserResponse;
import com.guesthouse.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(
            @Valid @RequestBody UserRegistrationRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Validation failed: " + errorMessage, "VALIDATION_ERROR"));
        }

        try {
            UserResponse userResponse = userService.registerUser(request);
            return ResponseEntity.ok(ApiResponse.success(userResponse, "User registered successfully"));
        } catch (DuplicateResourceException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage(), "DUPLICATE_RESOURCE"));
        } catch (BusinessValidationException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), "BUSINESS_VALIDATION_FAILED"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Registration failed. Please try again.", "SERVER_ERROR"));
        }
    }
    @PostMapping("/check-availability")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkAvailability(
            @Valid @RequestBody AvailabilityCheckRequest request) {

        Map<String, Boolean> availability = userService.checkAvailability(
                request.getEmail(), request.getPhoneNumber());

        return ResponseEntity.ok(ApiResponse.success(availability, "Availability check completed"));
    }
    @PostMapping("/login-flexible")
    public ResponseEntity<ApiResponse<UserResponse>> loginFlexible(
            @Valid @RequestBody FlexibleLoginRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid login credentials", "VALIDATION_ERROR"));
        }

        Optional<UserResponse> userResponse = userService.authenticateWithEmailOrPhone(
                request.getIdentifier(), request.getPassword());

        if (userResponse.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(userResponse.get(), "Login successful"));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid credentials", "AUTHENTICATION_FAILED"));
        }
    }

    @RestController
    public class HealthController {

        @GetMapping("/health")
        public String health() {
            return "Application is running!";
        }
    }
}
