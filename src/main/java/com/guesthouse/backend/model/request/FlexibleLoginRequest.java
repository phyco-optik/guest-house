package com.guesthouse.backend.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlexibleLoginRequest {

    @NotBlank(message = "Email or phone number is required")
    private String identifier; // Can be email or phone number

    @NotBlank(message = "Password is required")
    private String password;
}