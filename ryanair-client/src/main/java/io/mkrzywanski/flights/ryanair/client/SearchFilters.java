package io.mkrzywanski.flights.ryanair.client;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Advanced search filters for flight queries.
 *
 * This class provides a builder-style interface for adding optional
 * search parameters to flight queries.
 */
public class SearchFilters {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private String destinationCountry;
    private String destinationAirport;
    private BigDecimal maxPrice;
    private LocalTime outboundDepartureTimeFrom = LocalTime.of(0, 0);
    private LocalTime outboundDepartureTimeTo = LocalTime.of(23, 59);
    private LocalTime inboundDepartureTimeFrom = LocalTime.of(0, 0);
    private LocalTime inboundDepartureTimeTo = LocalTime.of(23, 59);
    private Map<String, String> customParams;

    public SearchFilters() {
        this.customParams = new HashMap<>();
    }

    /**
     * Sets the destination country code filter.
     */
    public SearchFilters destinationCountry(String destinationCountry) {
        this.destinationCountry = destinationCountry;
        return this;
    }

    /**
     * Sets the destination airport IATA code filter.
     */
    public SearchFilters destinationAirport(String destinationAirport) {
        this.destinationAirport = destinationAirport;
        return this;
    }

    /**
     * Sets the maximum price filter.
     */
    public SearchFilters maxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
        return this;
    }

    /**
     * Sets the outbound departure time range.
     */
    public SearchFilters outboundDepartureTime(LocalTime from, LocalTime to) {
        this.outboundDepartureTimeFrom = from;
        this.outboundDepartureTimeTo = to;
        return this;
    }

    /**
     * Sets the outbound departure time range (String overload for backward compatibility).
     */
    public SearchFilters outboundDepartureTime(String from, String to) {
        this.outboundDepartureTimeFrom = LocalTime.parse(from, TIME_FORMATTER);
        this.outboundDepartureTimeTo = LocalTime.parse(to, TIME_FORMATTER);
        return this;
    }

    /**
     * Sets the inbound departure time range.
     */
    public SearchFilters inboundDepartureTime(LocalTime from, LocalTime to) {
        this.inboundDepartureTimeFrom = from;
        this.inboundDepartureTimeTo = to;
        return this;
    }

    /**
     * Sets the inbound departure time range (String overload for backward compatibility).
     */
    public SearchFilters inboundDepartureTime(String from, String to) {
        this.inboundDepartureTimeFrom = LocalTime.parse(from, TIME_FORMATTER);
        this.inboundDepartureTimeTo = LocalTime.parse(to, TIME_FORMATTER);
        return this;
    }

    /**
     * Adds a custom parameter to the search.
     */
    public SearchFilters addCustomParam(String key, String value) {
        this.customParams.put(key, value);
        return this;
    }

    /**
     * Adds multiple custom parameters.
     */
    public SearchFilters addCustomParams(Map<String, String> params) {
        this.customParams.putAll(params);
        return this;
    }

    // Getters
    public String getDestinationCountry() {
        return destinationCountry;
    }

    public String getDestinationAirport() {
        return destinationAirport;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public LocalTime getOutboundDepartureTimeFrom() {
        return outboundDepartureTimeFrom;
    }

    public LocalTime getOutboundDepartureTimeTo() {
        return outboundDepartureTimeTo;
    }

    public LocalTime getInboundDepartureTimeFrom() {
        return inboundDepartureTimeFrom;
    }

    public LocalTime getInboundDepartureTimeTo() {
        return inboundDepartureTimeTo;
    }

    public Map<String, String> getCustomParams() {
        return customParams.isEmpty() ? null : customParams;
    }
}
