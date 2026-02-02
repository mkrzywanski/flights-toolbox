package io.mkrzywanski.flights.ryanair.model.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO for round-trip fares API response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RoundTripFaresResponse {
    @JsonProperty("fares")
    private List<RoundTripFare> fares;

    public RoundTripFaresResponse() {
    }

    public List<RoundTripFare> getFares() {
        return fares;
    }

    public void setFares(List<RoundTripFare> fares) {
        this.fares = fares;
    }

    public static class RoundTripFare {
        @JsonProperty("outbound")
        private FlightDto outbound;

        @JsonProperty("inbound")
        private FlightDto inbound;

        public RoundTripFare() {
        }

        public FlightDto getOutbound() {
            return outbound;
        }

        public void setOutbound(FlightDto outbound) {
            this.outbound = outbound;
        }

        public FlightDto getInbound() {
            return inbound;
        }

        public void setInbound(FlightDto inbound) {
            this.inbound = inbound;
        }
    }
}
