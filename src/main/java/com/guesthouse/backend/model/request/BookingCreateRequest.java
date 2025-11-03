package com.guesthouse.backend.model.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingCreateRequest {

    @NotNull(message = "Room ID is required")
    private Long roomId;

    @Future(message = "Check-in date must be in the future")
    @NotNull(message = "Check-in date is required")
    private LocalDate checkInDate;

    @Future(message = "Check-out date must be in the future")
    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;

    @NotNull(message = "Number of guests is required")
    @Positive(message = "Number of guests must be positive")
    private Integer numberOfGuests;

    @NotNull(message = "Guest information is required")
    @Size(min = 1, message = "At least one guest must be provided")
    private List<GuestCreateRequest> guests;

    @Size(max = 500, message = "Special requests must not exceed 500 characters")
    private String specialRequests;
}
