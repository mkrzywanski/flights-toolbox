package io.mkrzywanski.flights.ryanair.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Flight model.
 */
public class FlightTest {

    @Test
    public void testFlightCreation() {
        LocalDateTime departure = LocalDateTime.now();
        Flight flight = new Flight(
            "DUB", "Dublin, Ireland",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 1234",
            BigDecimal.valueOf(49.99),
            Currency.getInstance("EUR")
        );

        assertEquals("DUB", flight.getOrigin());
        assertEquals("LHR", flight.getDestination());
        assertEquals("FR 1234", flight.getFlightNumber());
        assertEquals(BigDecimal.valueOf(49.99), flight.getPrice());
        assertEquals(Currency.getInstance("EUR"), flight.getCurrency());
    }

    @Test
    public void testFlightEquality() {
        LocalDateTime departure = LocalDateTime.now();
        Flight flight1 = new Flight(
            "DUB", "Dublin, Ireland",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 1234",
            BigDecimal.valueOf(49.99),
            Currency.getInstance("EUR")
        );

        Flight flight2 = new Flight(
            "DUB", "Dublin, Ireland",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 1234",
            BigDecimal.valueOf(49.99),
            Currency.getInstance("EUR")
        );

        assertEquals(flight1, flight2);
        assertEquals(flight1.hashCode(), flight2.hashCode());
    }

    @Test
    public void testFlightInequality() {
        LocalDateTime departure = LocalDateTime.now();
        Flight flight1 = new Flight(
            "DUB", "Dublin, Ireland",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 1234",
            BigDecimal.valueOf(49.99),
            Currency.getInstance("EUR")
        );

        Flight flight2 = new Flight(
            "CDG", "Paris Charles de Gaulle, France",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 5678",
            BigDecimal.valueOf(59.99),
            Currency.getInstance("EUR")
        );

        assertNotEquals(flight1, flight2);
    }

    @Test
    public void testFlightToString() {
        LocalDateTime departure = LocalDateTime.of(2024, 1, 15, 10, 30);
        Flight flight = new Flight(
            "DUB", "Dublin, Ireland",
            "LHR", "London Heathrow, United Kingdom",
            departure,
            "FR 1234",
            BigDecimal.valueOf(49.99),
            Currency.getInstance("EUR")
        );

        String flightStr = flight.toString();
        assertNotNull(flightStr);
        assertTrue(flightStr.contains("DUB"));
        assertTrue(flightStr.contains("LHR"));
        assertTrue(flightStr.contains("FR 1234"));
    }
}
