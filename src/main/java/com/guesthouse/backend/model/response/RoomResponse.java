package com.guesthouse.backend.model.response;

import com.guesthouse.backend.entity.Room;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponse {
    private Long id;
    private String roomNumber;
    private Room.RoomType roomType;
    private String description;
    private BigDecimal pricePerNight;
    private Integer capacity;
    private Integer availableBeds;
    private Boolean available;
    private String amenities;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}