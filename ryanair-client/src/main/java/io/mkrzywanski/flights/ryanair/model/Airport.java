package io.mkrzywanski.flights.ryanair.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents an airport with IATA code and location information.
 */
public class Airport {
    @JsonProperty("iataCode")
    private String iataCode;

    @JsonProperty("name")
    private String name;

    @JsonProperty("countryName")
    private String countryName;

    public Airport() {
    }

    public Airport(String iataCode, String name, String countryName) {
        this.iataCode = iataCode;
        this.name = name;
        this.countryName = countryName;
    }

    public String getIataCode() {
        return iataCode;
    }

    public void setIataCode(String iataCode) {
        this.iataCode = iataCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    @Override
    public String toString() {
        return name + ", " + countryName;
    }
}
