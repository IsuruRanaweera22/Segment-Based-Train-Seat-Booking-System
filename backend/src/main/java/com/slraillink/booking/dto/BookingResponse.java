package com.slraillink.booking.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record BookingResponse(
        Long id,
        Long seatId,
        int coachNumber,
        int seatNumber,
        String fromStation,
        String toStation,
        String passengerName,
        String passengerEmail,
        BigDecimal fare,
        String status,
        Instant createdAt
) {
}
