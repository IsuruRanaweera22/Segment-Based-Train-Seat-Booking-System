package com.slraillink.booking.dto;

import java.math.BigDecimal;

public record FareQuoteDto(
        Long fromStationId,
        Long toStationId,
        double distanceKm,
        BigDecimal fare
) {
}
