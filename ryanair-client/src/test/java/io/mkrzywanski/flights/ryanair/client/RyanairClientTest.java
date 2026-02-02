package io.mkrzywanski.flights.ryanair.client;

import io.mkrzywanski.flights.ryanair.model.Flight;
import io.mkrzywanski.flights.ryanair.model.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RyanairClient.
 */
public class RyanairClientTest {

    private RyanairClient client;

    @BeforeEach
    public void setUp() {
        client = new RyanairClient(Currency.getInstance("EUR"));
    }

    @Test
    public void testClientCreation() {
        assertNotNull(client);
        assertEquals(Currency.getInstance("EUR"), client.getCurrency().orElse(null));
    }

    @Test
    public void testClientCreationWithoutCurrency() {
        RyanairClient clientNoCurrency = new RyanairClient();
        assertNotNull(clientNoCurrency);
        assertTrue(clientNoCurrency.getCurrency().isEmpty());
    }

    @Test
    public void testSearchFiltersBuilder() {
        SearchFilters filters = new SearchFilters()
                .destinationCountry("GB")
                .destinationAirport("LHR")
                .maxPrice(BigDecimal.valueOf(100));

        assertEquals("GB", filters.getDestinationCountry());
        assertEquals("LHR", filters.getDestinationAirport());
        assertEquals(BigDecimal.valueOf(100), filters.getMaxPrice());
    }

    @Test
    public void testSearchFiltersCustomParams() {
        SearchFilters filters = new SearchFilters()
                .addCustomParam("key1", "value1")
                .addCustomParam("key2", "value2");

        assertNotNull(filters.getCustomParams());
        assertEquals("value1", filters.getCustomParams().get("key1"));
        assertEquals("value2", filters.getCustomParams().get("key2"));
    }

    @Test
    public void testSearchFiltersDepartureTime() {
        SearchFilters filters = new SearchFilters()
                .outboundDepartureTime("08:00", "18:00")
                .inboundDepartureTime("10:00", "20:00");

        assertEquals("08:00", filters.getOutboundDepartureTimeFrom());
        assertEquals("18:00", filters.getOutboundDepartureTimeTo());
        assertEquals("10:00", filters.getInboundDepartureTimeFrom());
        assertEquals("20:00", filters.getInboundDepartureTimeTo());
    }

    @Test
    public void testNumQueriesInitialization() {
        assertEquals(0, client.getNumQueries());
    }

    @Test
    public void testSearchFlightsOneWay() {
        try {
            // Search for one-way flights from Dublin to London for the next 7 days
            LocalDate today = LocalDate.now();
            LocalDate nextWeek = today.plusDays(7);

            List<Flight> flights = client.searchCheapestFlights(
                    "DUB",                    // Departure airport
                    today.toString(),         // From date
                    nextWeek.toString(),      // To date
                    "08:00",                  // Departure time from
                    "20:00"                   // Departure time to
            );

            // Assertions
            assertNotNull(flights);
            assertTrue(flights.size() > 0, "Should find at least one flight");

            // Verify flight properties
            for (Flight flight : flights) {
                assertNotNull(flight.getOrigin());
                assertNotNull(flight.getDestination());
                assertNotNull(flight.getFlightNumber());
                assertNotNull(flight.getPrice());
                assertNotNull(flight.getCurrency());
                assertEquals(Currency.getInstance("EUR"), flight.getCurrency());
                assertTrue(flight.getPrice().compareTo(BigDecimal.ZERO) >= 0);
            }

            // Verify API was called
            assertTrue(client.getNumQueries() > 0);

            System.out.println("Found " + flights.size() + " flights:");
            flights.forEach(flight -> System.out.println("  " + flight));

        } finally {
            client.close();
        }
    }

    @Test
    public void testSearchFlightsWithFilters() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate nextWeek = today.plusDays(7);

            SearchFilters filters = new SearchFilters()
                    .destinationAirport("LHR")
                    .maxPrice(BigDecimal.valueOf(150));

            List<Flight> flights = client.searchCheapestFlights(
                    "DUB",
                    today.toString(),
                    nextWeek.toString(),
                    "08:00",
                    "20:00",
                    filters
            );

            assertNotNull(flights);

            // Verify all flights match the filter criteria
            for (Flight flight : flights) {
                assertNotNull(flight);
                assertTrue(flight.getPrice().compareTo(BigDecimal.valueOf(150)) <= 0,
                        "Flight price should be <= 150");
            }

            System.out.println("Found " + flights.size() + " flights with filters:");
            flights.forEach(flight -> System.out.println("  " + flight));

        } finally {
            client.close();
        }
    }

    @Test
    public void testSearchRoundTripFlights() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate nextWeek = today.plusDays(7);
            LocalDate twoWeeks = today.plusDays(14);

            List<Trip> trips = client.searchCheapestRoundTripFlights(
                    "DUB",                    // Departure airport
                    today.toString(),         // Outbound from date
                    nextWeek.toString(),      // Outbound to date
                    nextWeek.toString(),      // Return from date
                    twoWeeks.toString()       // Return to date
            );

            // Assertions
            assertNotNull(trips);
            assertTrue(trips.size() > 0, "Should find at least one round-trip");

            // Verify trip properties
            for (Trip trip : trips) {
                assertNotNull(trip.getOutbound());
                assertNotNull(trip.getInbound());
                assertNotNull(trip.getTotalPrice());

                Flight outbound = trip.getOutbound();
                Flight inbound = trip.getInbound();

                assertNotNull(outbound.getOrigin());
                assertNotNull(inbound.getDestination());
                assertEquals(Currency.getInstance("EUR"), outbound.getCurrency());
                assertEquals(Currency.getInstance("EUR"), inbound.getCurrency());

                // Verify total price is sum of both flights
                BigDecimal expectedTotal = outbound.getPrice().add(inbound.getPrice());
                assertEquals(expectedTotal, trip.getTotalPrice());
            }

            // Verify API was called
            assertTrue(client.getNumQueries() > 0);

            System.out.println("Found " + trips.size() + " round-trip options:");
            trips.forEach(trip -> System.out.println("  " + trip));

        } finally {
            client.close();
        }
    }

    // Note: Integration tests with actual API calls require network access
    // These tests will make real HTTP requests to the Ryanair API
}
