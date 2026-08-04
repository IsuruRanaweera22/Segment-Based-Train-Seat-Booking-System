package com.slraillink.booking.dto;

import java.util.List;

public record SeatMapDto(
        Long fromStationId,
        Long toStationId,
        List<SeatMapRowDto> rows
) {
}
