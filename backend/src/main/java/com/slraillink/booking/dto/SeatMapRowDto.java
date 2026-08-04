package com.slraillink.booking.dto;

import java.math.BigDecimal;
import java.util.List;

public record SeatMapRowDto(
        Long seatId,
        int coachNumber,
        int seatNumber,
        boolean available,
        BigDecimal fare,
        List<SegmentBookingDto> segments
) {
}
