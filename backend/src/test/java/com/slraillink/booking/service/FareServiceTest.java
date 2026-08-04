package com.slraillink.booking.service;

import com.slraillink.booking.config.FareProperties;
import com.slraillink.booking.domain.Station;
import com.slraillink.booking.exception.InvalidJourneyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FareServiceTest {

    private FareService fareService;

    @BeforeEach
    void setUp() {
        FareProperties props = new FareProperties();
        props.setRatePerKm(new BigDecimal("2.50"));
        props.setReservedSurcharge(BigDecimal.ONE);
        fareService = new FareService(props);
    }

    @Test
    void calculatesDistanceBasedFare() {
        Station from = station(1, 0);
        Station to = station(6, 124);

        assertEquals(310.00, fareService.calculateFare(from, to).doubleValue(), 0.01);
    }

    @Test
    void rejectsSameStation() {
        Station station = station(1, 0);
        assertThrows(InvalidJourneyException.class, () -> fareService.validateJourney(station, station));
    }

    @Test
    void rejectsBackwardTravel() {
        Station kandy = station(6, 124);
        Station colombo = station(1, 0);
        assertThrows(InvalidJourneyException.class, () -> fareService.validateJourney(kandy, colombo));
    }

    private Station station(int order, double km) {
        Station station = new Station();
        station.setSequenceOrder(order);
        station.setDistanceKm(km);
        return station;
    }
}
