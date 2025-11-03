package com.guesthouse.backend.model.request;

import com.guesthouse.backend.entity.Booking;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingUpdateRequest {

    @Future(message = "Check-in date must be in the future")
    private LocalDate checkInDate;

    @Future(message = "Check-out date must be in the future")
    private LocalDate checkOutDate;

    @NotNull(message = "Booking status is required")
    private Booking.BookingStatus status;

    @Size(max = 500, message = "Special requests must not exceed 500 characters")
    private String specialRequests;
}