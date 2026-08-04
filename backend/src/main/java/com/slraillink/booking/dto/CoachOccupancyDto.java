package com.slraillink.booking.dto;

public record CoachOccupancyDto(
        int coachNumber,
        long bookedSegments,
        long totalSeats
) {
}
