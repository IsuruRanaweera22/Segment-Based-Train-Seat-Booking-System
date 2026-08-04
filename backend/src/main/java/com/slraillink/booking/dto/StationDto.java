package com.slraillink.booking.dto;

public record StationDto(Long id, String code, String name, int sequenceOrder, double distanceKm) {
}
