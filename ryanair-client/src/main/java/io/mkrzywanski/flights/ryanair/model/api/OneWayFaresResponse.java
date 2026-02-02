package io.mkrzywanski.flights.ryanair.model.api;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO for one-way fares API response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OneWayFaresResponse {
    @JsonProperty("fares")
    private List<OneWayFare> fares;

    public OneWayFaresResponse() {
    }

    public List<OneWayFare> getFares() {
        return fares;
    }

    public void setFares(List<OneWayFare> fares) {
        this.fares = fares;
    }

    public static class OneWayFare {
        @JsonProperty("outbound")
        private FlightDto outbound;

        public OneWayFare() {
        }

        public FlightDto getOutbound() {
            return outbound;
        }

        public void setOutbound(FlightDto outbound) {
            this.outbound = outbound;
        }
    }
}
