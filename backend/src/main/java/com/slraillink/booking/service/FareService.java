package com.slraillink.booking.service;

import com.slraillink.booking.config.FareProperties;
import com.slraillink.booking.domain.Station;
import com.slraillink.booking.exception.InvalidJourneyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FareService {

    private final FareProperties fareProperties;

    public FareService(FareProperties fareProperties) {
        this.fareProperties = fareProperties;
    }

    public double journeyDistanceKm(Station from, Station to) {
        validateJourney(from, to);
        return to.getDistanceKm() - from.getDistanceKm();
    }

    public BigDecimal calculateFare(Station from, Station to) {
        double distance = journeyDistanceKm(from, to);
        BigDecimal base = fareProperties.getRatePerKm()
                .multiply(BigDecimal.valueOf(distance));
        return base.multiply(fareProperties.getReservedSurcharge())
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void validateJourney(Station from, Station to) {
        if (from.getId().equals(to.getId())) {
            throw new InvalidJourneyException("Origin and destination must be different stations");
        }
        if (from.getSequenceOrder() >= to.getSequenceOrder()) {
            throw new InvalidJourneyException("Destination must be further along the route than origin");
        }
    }
}
