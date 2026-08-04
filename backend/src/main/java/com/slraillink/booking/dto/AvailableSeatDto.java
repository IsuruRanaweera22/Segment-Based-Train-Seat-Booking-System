package com.slraillink.booking.dto;

import java.math.BigDecimal;
import java.util.List;

public record AvailableSeatDto(
        Long seatId,
        int coachNumber,
        int seatNumber,
        BigDecimal fare,
        List<SegmentBookingDto> existingBookings
) {
}
