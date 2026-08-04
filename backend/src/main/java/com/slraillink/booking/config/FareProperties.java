package com.slraillink.booking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "booking.fare")
public class FareProperties {

    private BigDecimal ratePerKm = new BigDecimal("2.50");
    private BigDecimal reservedSurcharge = BigDecimal.ONE;

    public BigDecimal getRatePerKm() {
        return ratePerKm;
    }

    public void setRatePerKm(BigDecimal ratePerKm) {
        this.ratePerKm = ratePerKm;
    }

    public BigDecimal getReservedSurcharge() {
        return reservedSurcharge;
    }

    public void setReservedSurcharge(BigDecimal reservedSurcharge) {
        this.reservedSurcharge = reservedSurcharge;
    }
}
