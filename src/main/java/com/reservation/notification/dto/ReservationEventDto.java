package com.reservation.notification.dto;

import java.time.LocalDateTime;

public record ReservationEventDto(
        Long reservationId,
        String email,
        String concertName,
        LocalDateTime concertDate,
        String seatNumber,
        String eventType,
        LocalDateTime timestamp
) { }
