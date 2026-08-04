package com.slraillink.booking.dto;

import java.math.BigDecimal;
import java.util.List;

public record AdminStatsDto(
        long totalSeats,
        long confirmedBookings,
        BigDecimal totalRevenue,
        List<CoachOccupancyDto> coachOccupancy
) {
}
