package io.mkrzywanski.flights.ryanair.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a round-trip flight with outbound and return flights.
 */
public class Trip {
    @JsonProperty("outbound")
    private Flight outbound;

    @JsonProperty("inbound")
    private Flight inbound;

    @JsonProperty("totalPrice")
    private BigDecimal totalPrice;

    public Trip() {
    }

    public Trip(Flight outbound, Flight inbound, BigDecimal totalPrice) {
        this.outbound = outbound;
        this.inbound = inbound;
        this.totalPrice = totalPrice;
    }

    public Flight getOutbound() {
        return outbound;
    }

    public void setOutbound(Flight outbound) {
        this.outbound = outbound;
    }

    public Flight getInbound() {
        return inbound;
    }

    public void setInbound(Flight inbound) {
        this.inbound = inbound;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Trip trip = (Trip) o;
        return Objects.equals(outbound, trip.outbound) &&
               Objects.equals(inbound, trip.inbound);
    }

    @Override
    public int hashCode() {
        return Objects.hash(outbound, inbound);
    }

    @Override
    public String toString() {
        return String.format(
            "Trip [%s] -> [%s] | Total: %s %s",
            outbound.getOrigin() + "-" + outbound.getDestination(),
            inbound.getOrigin() + "-" + inbound.getDestination(),
            totalPrice,
            outbound.getCurrency()
        );
    }
}
