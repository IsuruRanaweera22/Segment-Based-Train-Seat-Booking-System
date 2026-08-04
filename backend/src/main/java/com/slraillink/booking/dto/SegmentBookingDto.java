package com.slraillink.booking.dto;

public record SegmentBookingDto(
        Long bookingId,
        String fromStation,
        String toStation,
        int fromOrder,
        int toOrder
) {
}
