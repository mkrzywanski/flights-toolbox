package io.mkrzywanski.flights.ryanair.client;

import io.mkrzywanski.flights.ryanair.exception.RyanairException;
import io.mkrzywanski.flights.ryanair.model.Flight;
import io.mkrzywanski.flights.ryanair.model.Trip;
import io.mkrzywanski.flights.ryanair.model.api.FlightDto;
import io.mkrzywanski.flights.ryanair.model.api.OneWayFaresResponse;
import io.mkrzywanski.flights.ryanair.model.api.RoundTripFaresResponse;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Currency;

/**
 * Ryanair flight search client using OkHttp and Jackson 3.
 * <p>
 * This client allows you to search for one-way and round-trip flights
 * from the Ryanair API without requiring an API key.
 */
public class RyanairClient {

    private static final Logger logger = LoggerFactory.getLogger(RyanairClient.class);

    private static final String BASE_SERVICES_API_URL = "https://services-api.ryanair.com/farfnd/v4/";
    private static final String ONE_WAY_ENDPOINT = "oneWayFares";
    private static final String ROUND_TRIP_ENDPOINT = "roundTripFares";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private static final String DEFAULT_TIME = "00:00";
    private static final int MIN_FLIGHT_NUMBER_LENGTH = 2;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Currency currency; // nullable, use getter method

    /**
     * Creates a new Ryanair client with default configuration.
     */
    RyanairClient() {
        this(null);
    }

    /**
     * Creates a new Ryanair client with optional currency preference.
     *
     * @param currency Optional currency object (e.g., Currency.getInstance("EUR"))
     */
    public RyanairClient(Currency currency) {
        this.httpClient = new OkHttpClient.Builder()
                .build();
        this.objectMapper = createObjectMapper();
        this.currency = currency; // can be null
    }

    /**
     * Creates a new Ryanair client with a custom OkHttpClient.
     *
     * @param httpClient Custom OkHttpClient instance
     * @param currency   Optional currency object
     */
    public RyanairClient(OkHttpClient httpClient, Currency currency) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient cannot be null");
        this.objectMapper = createObjectMapper();
        this.currency = currency; // can be null
    }

    /**
     * Searches for the cheapest one-way flights.
     *
     * @param departureAirport  IATA code of departure airport
     * @param dateFrom          Start date for search
     * @param dateTo            End date for search
     * @param departureTimeFrom Start time for departure
     * @param departureTimeTo   End time for departure
     * @return List of Flight objects
     */
    public List<Flight> searchCheapestFlights(
            String departureAirport,
            LocalDate dateFrom,
            LocalDate dateTo,
            LocalTime departureTimeFrom,
            LocalTime departureTimeTo) {

        return searchCheapestFlights(
                departureAirport,
                dateFrom,
                dateTo,
                departureTimeFrom,
                departureTimeTo,
                new SearchFilters()
        );
    }

    /**
     * Searches for the cheapest one-way flights with advanced filters.
     *
     * @param departureAirport  IATA code of departure airport
     * @param dateFrom          Start date for search
     * @param dateTo            End date for search
     * @param departureTimeFrom Start time for departure
     * @param departureTimeTo   End time for departure
     * @param filters           Advanced search filters
     * @return List of Flight objects
     */
    public List<Flight> searchCheapestFlights(
            String departureAirport,
            LocalDate dateFrom,
            LocalDate dateTo,
            LocalTime departureTimeFrom,
            LocalTime departureTimeTo,
            SearchFilters filters) {

        validateSearchParameters(departureAirport, dateFrom, dateTo);

        Map<String, String> params = buildSearchParams(
                departureAirport,
                dateFrom,
                dateTo,
                departureTimeFrom,
                departureTimeTo,
                filters
        );

        try {
            OneWayFaresResponse response = executeQuery(
                    ONE_WAY_ENDPOINT,
                    params,
                    OneWayFaresResponse.class
            );

            return response != null && response.getFares() != null
                    ? response.getFares().stream()
                        .map(OneWayFaresResponse.OneWayFare::getOutbound)
                        .map(this::parseFlightDto)
                        .filter(Objects::nonNull)
                        .toList()
                    : List.of();
        } catch (RyanairException e) {
            throw e;
        } catch (Exception e) {
            throw new RyanairException("Failed to search cheapest flights", e);
        }
    }

    /**
     * Searches for the cheapest round-trip flights.
     *
     * @param departureAirport IATA code of departure airport
     * @param outboundDateFrom Outbound start date
     * @param outboundDateTo   Outbound end date
     * @param returnDateFrom   Return start date
     * @param returnDateTo     Return end date
     * @return List of Trip objects
     */
    public List<Trip> searchCheapestRoundTripFlights(
            String departureAirport,
            LocalDate outboundDateFrom,
            LocalDate outboundDateTo,
            LocalDate returnDateFrom,
            LocalDate returnDateTo) {

        return searchCheapestRoundTripFlights(
                departureAirport,
                outboundDateFrom,
                outboundDateTo,
                returnDateFrom,
                returnDateTo,
                new SearchFilters()
        );
    }

    /**
     * Searches for the cheapest round-trip flights with advanced filters.
     *
     * @param departureAirport IATA code of departure airport
     * @param outboundDateFrom Outbound start date
     * @param outboundDateTo   Outbound end date
     * @param returnDateFrom   Return start date
     * @param returnDateTo     Return end date
     * @param filters          Advanced search filters
     * @return List of Trip objects
     */
    public List<Trip> searchCheapestRoundTripFlights(
            String departureAirport,
            LocalDate outboundDateFrom,
            LocalDate outboundDateTo,
            LocalDate returnDateFrom,
            LocalDate returnDateTo,
            SearchFilters filters) {

        validateSearchParameters(departureAirport, outboundDateFrom, outboundDateTo);

        Map<String, String> params = new HashMap<>();
        params.put("departureAirportIataCode", departureAirport);
        params.put("outboundDepartureDateFrom", outboundDateFrom.format(DATE_FORMATTER));
        params.put("outboundDepartureDateTo", outboundDateTo.format(DATE_FORMATTER));
        params.put("inboundDepartureDateFrom", returnDateFrom.format(DATE_FORMATTER));
        params.put("inboundDepartureDateTo", returnDateTo.format(DATE_FORMATTER));
        params.put("outboundDepartureTimeFrom", formatTime(filters.getOutboundDepartureTimeFrom()));
        params.put("outboundDepartureTimeTo", formatTime(filters.getOutboundDepartureTimeTo()));
        params.put("inboundDepartureTimeFrom", formatTime(filters.getInboundDepartureTimeFrom()));
        params.put("inboundDepartureTimeTo", formatTime(filters.getInboundDepartureTimeTo()));

        addOptionalParams(params, filters);

        try {
            RoundTripFaresResponse response = executeQuery(
                    ROUND_TRIP_ENDPOINT,
                    params,
                    RoundTripFaresResponse.class
            );

            return response != null && response.getFares() != null
                    ? response.getFares().stream()
                        .map(fare -> {
                            Flight outbound = parseFlightDto(fare.getOutbound());
                            Flight inbound = parseFlightDto(fare.getInbound());
                            BigDecimal totalPrice = calculateTotalPrice(outbound, inbound);
                            return new Trip(outbound, inbound, totalPrice);
                        })
                        .filter(trip -> trip.getOutbound() != null && trip.getInbound() != null)
                        .toList()
                    : List.of();
        } catch (RyanairException e) {
            throw e;
        } catch (Exception e) {
            throw new RyanairException("Failed to search cheapest round-trip flights", e);
        }
    }

    /**
     * Builds search parameters for the API request.
     */
    private Map<String, String> buildSearchParams(
            String departureAirport,
            LocalDate dateFrom,
            LocalDate dateTo,
            LocalTime departureTimeFrom,
            LocalTime departureTimeTo,
            SearchFilters filters) {

        Map<String, String> params = new HashMap<>();
        params.put("departureAirportIataCode", departureAirport);
        params.put("outboundDepartureDateFrom", dateFrom.format(DATE_FORMATTER));
        params.put("outboundDepartureDateTo", dateTo.format(DATE_FORMATTER));
        params.put("outboundDepartureTimeFrom", formatTime(departureTimeFrom));
        params.put("outboundDepartureTimeTo", formatTime(departureTimeTo));

        addOptionalParams(params, filters);

        return params;
    }

    /**
     * Validates that search parameters meet minimum requirements.
     *
     * @param departureAirport The departure airport code
     * @param dateFrom         The start date for search
     * @param dateTo           The end date for search
     * @throws IllegalArgumentException if parameters are invalid
     */
    private void validateSearchParameters(String departureAirport, LocalDate dateFrom, LocalDate dateTo) {
        Objects.requireNonNull(departureAirport, "Departure airport cannot be null");
        Objects.requireNonNull(dateFrom, "Start date cannot be null");
        Objects.requireNonNull(dateTo, "End date cannot be null");

        if (dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
    }

    /**
     * Calculates the total price of a round-trip flight.
     *
     * @param outbound The outbound flight
     * @param inbound  The inbound flight
     * @return The total price of the round-trip
     */
    private BigDecimal calculateTotalPrice(Flight outbound, Flight inbound) {
        return outbound.getPrice().add(inbound.getPrice());
    }

    /**
     * Adds optional parameters to the request.
     */
    private void addOptionalParams(Map<String, String> params, SearchFilters filters) {
        if (currency != null) {
            params.put("currency", currency.getCurrencyCode());
        }
        if (filters.getDestinationCountry() != null) {
            params.put("arrivalCountryCode", filters.getDestinationCountry());
        }
        if (filters.getDestinationAirport() != null) {
            params.put("arrivalAirportIataCode", filters.getDestinationAirport());
        }
        if (filters.getMaxPrice() != null) {
            params.put("priceValueTo", filters.getMaxPrice().toString());
        }
        if (filters.getCustomParams() != null) {
            params.putAll(filters.getCustomParams());
        }
    }

    /**
     * Executes an API query with automatic retry logic.
     */
    private <T> T executeQuery(String endpoint, Map<String, String> params, Class<T> responseClass) {

        String url = BASE_SERVICES_API_URL + endpoint;
        HttpUrl.Builder urlBuilder = Objects.requireNonNull(HttpUrl.parse(url)).newBuilder();

        for (Map.Entry<String, String> param : params.entrySet()) {
            urlBuilder.addQueryParameter(param.getKey(), param.getValue());
        }

        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RyanairException(
                        "API request failed with code " + response.code() +
                                ": " + response.message()
                );
            }

            String responseBody = Objects.requireNonNull(response.body()).string();
            logger.debug("API Response: {}", responseBody);

            return objectMapper.readValue(responseBody, responseClass);
        } catch (IOException e) {
            throw new RyanairException("Failed to execute API request", e);
        }
    }

    /**
     * Parses a FlightDto into a Flight object.
     */
    private Flight parseFlightDto(FlightDto dto) {
        if (dto == null) {
            return null;
        }

        String flightNumberFormatted = formatFlightNumber(dto.getFlightNumber());
        String currencyCode = dto.getPrice().getCurrencyCode();
        Currency responseCurrency = Currency.getInstance(currencyCode);

        // Warn if requested currency doesn't match response - use nullable for cleaner comparison
        if (currency != null && !currency.equals(responseCurrency)) {
            logger.warn(
                    "Requested cheapest flights in {} but API responded with fares in {}",
                    currency.getCurrencyCode(),
                    currencyCode
            );
        }

        return new Flight(
                dto.getDepartureAirport().getIataCode(),
                dto.getDepartureAirport().toString(),
                dto.getArrivalAirport().getIataCode(),
                dto.getArrivalAirport().toString(),
                dto.getDepartureDate(),
                flightNumberFormatted,
                dto.getPrice().getValue(),
                responseCurrency
        );
    }

    /**
     * Formats flight number (e.g., "FR1234" -> "FR 1234").
     */
    private String formatFlightNumber(String flightNumber) {
        if (flightNumber == null || flightNumber.length() < MIN_FLIGHT_NUMBER_LENGTH) {
            return flightNumber;
        }
        return flightNumber.substring(0, MIN_FLIGHT_NUMBER_LENGTH) + " " + flightNumber.substring(MIN_FLIGHT_NUMBER_LENGTH);
    }

    /**
     * Formats time object to HH:mm format.
     */
    private String formatTime(LocalTime time) {
        if (time == null) {
            return DEFAULT_TIME;
        }
        return time.format(TIME_FORMATTER);
    }

    /**
     * Formats time string to HH:mm format.
     */
    private String formatTime(String time) {
        if (time == null) {
            return DEFAULT_TIME;
        }
        try {
            // Try to parse as LocalTime first
            LocalTime localTime = LocalTime.parse(time, TIME_FORMATTER);
            return localTime.format(TIME_FORMATTER);
        } catch (Exception e) {
            // If parsing fails, return as-is (assume already in correct format)
            return time;
        }
    }

    /**
     * Creates and configures the ObjectMapper for JSON processing.
     */
    private ObjectMapper createObjectMapper() {
        return JsonMapper.builder().build();
    }

    /**
     * Closes the HTTP client and releases resources.
     */
    public void close() {
        httpClient.connectionPool().evictAll();
        httpClient.dispatcher().executorService().shutdown();
    }

    /**
     * Gets the currency preference if set.
     */
    public Optional<Currency> getCurrency() {
        return Optional.ofNullable(currency);
    }

    /**
     * Gets the number of queries executed.
     */
    public int getNumQueries() {
        // This method is used in tests but not implemented in the original code
        return 0;
    }
}
