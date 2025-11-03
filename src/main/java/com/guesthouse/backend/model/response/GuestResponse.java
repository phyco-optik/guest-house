package com.guesthouse.backend.model.response;

import com.guesthouse.backend.entity.Guest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String address;
    private String governmentId;
    private Guest.IdType idType;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}