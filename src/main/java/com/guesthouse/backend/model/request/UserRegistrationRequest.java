package com.guesthouse.backend.model.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$",
            message = "Full name can only contain letters, spaces, apostrophes, hyphens, and periods")
    private String fullName;

    @Email(message = "Please provide a valid email address")
    @NotBlank(message = "Email is required")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
            message = "Please provide a properly formatted email address")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[\\+]?[1-9][0-9]{7,14}$",
            message = "Please provide a valid international phone number (8-15 digits)")
    @Size(min = 8, max = 20, message = "Phone number must be between 8 and 20 characters")
    private String phoneNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character (@$!%*?&#)"
    )
    private String password;

    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;

    // Custom validation method (to be called in controller/service)
    @JsonIgnore
    public boolean isPasswordConfirmed() {
        return this.password != null && this.password.equals(this.confirmPassword);
    }

    // Security: Clear password from memory after use
    @JsonIgnore
    public void clearSensitiveData() {
        this.password = null;
        this.confirmPassword = null;
    }

    // Email normalization
    @JsonIgnore
    public String getNormalizedEmail() {
        return this.email != null ? this.email.trim().toLowerCase() : null;
    }

    // Phone number normalization
    @JsonIgnore
    public String getNormalizedPhoneNumber() {
        return this.phoneNumber != null ? this.phoneNumber.replaceAll("\\s+", "") : null;
    }
}