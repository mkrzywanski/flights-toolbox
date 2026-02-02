package io.mkrzywanski.flights.ryanair.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Trip model.
 */
public class TripTest {

    @Test
    public void testTripCreation() {
        LocalDateTime departure = LocalDateTime.now();
        Flight outbound = new Flight(
            "DUB", "Dublin, Ireland",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 1234",
            BigDecimal.valueOf(49.99),
            Currency.getInstance("EUR")
        );

        Flight inbound = new Flight(
            "LHR", "London Heathrow, United Kingdom",
            "DUB", "Dublin, Ireland",
            departure.plusDays(7),
            "FR 5678",
            BigDecimal.valueOf(45.99),
            Currency.getInstance("EUR")
        );

        Trip trip = new Trip(outbound, inbound, BigDecimal.valueOf(95.98));

        assertEquals(outbound, trip.getOutbound());
        assertEquals(inbound, trip.getInbound());
        assertEquals(BigDecimal.valueOf(95.98), trip.getTotalPrice());
    }

    @Test
    public void testTripEquality() {
        LocalDateTime departure = LocalDateTime.now();
        Flight outbound = new Flight(
            "DUB", "Dublin, Ireland",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 1234",
            BigDecimal.valueOf(49.99),
            Currency.getInstance("EUR")
        );

        Flight inbound = new Flight(
            "LHR", "London Heathrow, United Kingdom",
            "DUB", "Dublin, Ireland",
            departure.plusDays(7),
            "FR 5678",
            BigDecimal.valueOf(45.99),
            Currency.getInstance("EUR")
        );

        Trip trip1 = new Trip(outbound, inbound, BigDecimal.valueOf(95.98));
        Trip trip2 = new Trip(outbound, inbound, BigDecimal.valueOf(95.98));

        assertEquals(trip1, trip2);
        assertEquals(trip1.hashCode(), trip2.hashCode());
    }

    @Test
    public void testTripToString() {
        LocalDateTime departure = LocalDateTime.now();
        Flight outbound = new Flight(
            "DUB", "Dublin, Ireland",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 1234",
            BigDecimal.valueOf(49.99),
            Currency.getInstance("EUR")
        );

        Flight inbound = new Flight(
            "LHR", "London Heathrow, United Kingdom",
            "DUB", "Dublin, Ireland",
            departure.plusDays(7),
            "FR 5678",
            BigDecimal.valueOf(45.99),
            Currency.getInstance("EUR")
        );

        Trip trip = new Trip(outbound, inbound, BigDecimal.valueOf(95.98));
        String tripStr = trip.toString();

        assertNotNull(tripStr);
        assertTrue(tripStr.contains("DUB"));
        assertTrue(tripStr.contains("LHR"));
    }
}
