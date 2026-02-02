package io.mkrzywanski.flights.ryanair.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * Represents the price information of a flight.
 */
public class Price {
    @JsonProperty("value")
    private BigDecimal value;

    @JsonProperty("currencyCode")
    private String currencyCode;

    public Price() {
    }

    public Price(BigDecimal value, String currencyCode) {
        this.value = value;
        this.currencyCode = currencyCode;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }
}
