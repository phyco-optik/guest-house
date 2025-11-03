package com.guesthouse.backend.model.request;

import com.guesthouse.backend.entity.Room;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomSearchRequest {

    @Future(message = "Check-in date must be in the future")
    @NotNull(message = "Check-in date is required")
    private LocalDate checkInDate;

    @Future(message = "Check-out date must be in the future")
    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;

    @Positive(message = "Number of guests must be positive")
    @NotNull(message = "Number of guests is required")
    private Integer numberOfGuests;

    private Room.RoomType roomType;
    private BigDecimal maxPricePerNight;
    private String amenities;
}