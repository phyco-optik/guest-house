package com.guesthouse.backend.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomUpdateRequest {

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal pricePerNight;

    @Min(value = 1, message = "Available beds must be at least 1")
    private Integer availableBeds;

    @NotNull(message = "Availability status is required")
    private Boolean available;

    @Size(max = 1000, message = "Amenities must not exceed 1000 characters")
    private String amenities;
}