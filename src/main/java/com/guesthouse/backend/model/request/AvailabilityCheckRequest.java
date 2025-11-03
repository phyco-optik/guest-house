package com.guesthouse.backend.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityCheckRequest {

    @Email(message = "Please provide a valid email address")
    private String email;

    @Pattern(regexp = "^[\\+]?[1-9][0-9]{7,14}$",
            message = "Please provide a valid international phone number")
    private String phoneNumber;
}