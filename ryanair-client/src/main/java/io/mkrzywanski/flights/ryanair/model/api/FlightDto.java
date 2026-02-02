package io.mkrzywanski.flights.ryanair.model.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.mkrzywanski.flights.ryanair.model.Airport;
import io.mkrzywanski.flights.ryanair.model.Price;
import java.time.LocalDateTime;

/**
 * DTO for API response containing flight information.
 */
public class FlightDto {
    @JsonProperty("flightNumber")
    private String flightNumber;

    @JsonProperty("departureDate")
    private LocalDateTime departureDate;

    @JsonProperty("departureAirport")
    private Airport departureAirport;

    @JsonProperty("arrivalAirport")
    private Airport arrivalAirport;

    @JsonProperty("price")
    private Price price;

    public FlightDto() {
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public LocalDateTime getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDateTime departureDate) {
        this.departureDate = departureDate;
    }

    public Airport getDepartureAirport() {
        return departureAirport;
    }

    public void setDepartureAirport(Airport departureAirport) {
        this.departureAirport = departureAirport;
    }

    public Airport getArrivalAirport() {
        return arrivalAirport;
    }

    public void setArrivalAirport(Airport arrivalAirport) {
        this.arrivalAirport = arrivalAirport;
    }

    public Price getPrice() {
        return price;
    }

    public void setPrice(Price price) {
        this.price = price;
    }
}
