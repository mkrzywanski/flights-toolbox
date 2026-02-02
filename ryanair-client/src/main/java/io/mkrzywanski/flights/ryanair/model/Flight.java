package io.mkrzywanski.flights.ryanair.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Objects;

/**
 * Represents a single flight with departure and arrival information.
 */
public class Flight {
    @JsonProperty("origin")
    private String origin;

    @JsonProperty("originFull")
    private String originFull;

    @JsonProperty("destination")
    private String destination;

    @JsonProperty("destinationFull")
    private String destinationFull;

    @JsonProperty("departureTime")
    private LocalDateTime departureTime;

    @JsonProperty("flightNumber")
    private String flightNumber;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("currency")
    private Currency currency;

    public Flight() {
    }

    public Flight(String origin, String originFull, String destination,
                  String destinationFull, LocalDateTime departureTime,
                  String flightNumber, BigDecimal price, Currency currency) {
        this.origin = origin;
        this.originFull = originFull;
        this.destination = destination;
        this.destinationFull = destinationFull;
        this.departureTime = departureTime;
        this.flightNumber = flightNumber;
        this.price = price;
        this.currency = currency;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getOriginFull() {
        return originFull;
    }

    public void setOriginFull(String originFull) {
        this.originFull = originFull;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getDestinationFull() {
        return destinationFull;
    }

    public void setDestinationFull(String destinationFull) {
        this.destinationFull = destinationFull;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Flight flight = (Flight) o;
        return Objects.equals(origin, flight.origin) &&
               Objects.equals(destination, flight.destination) &&
               Objects.equals(departureTime, flight.departureTime) &&
               Objects.equals(flightNumber, flight.flightNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(origin, destination, departureTime, flightNumber);
    }

    @Override
    public String toString() {
        return String.format(
            "%s -> %s | Flight: %s | Departure: %s | Price: %s %s",
            origin, destination, flightNumber, departureTime, price,
            currency != null ? currency.getCurrencyCode() : "N/A"
        );
    }
}
