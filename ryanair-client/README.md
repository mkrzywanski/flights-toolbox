# Java Ryanair Flight Search Client

A comprehensive Java client for searching Ryanair flights using the Ryanair API. Built with OkHttp3 and Jackson 3 following Java best practices.

## Features

- **One-way flight search**: Search for the cheapest one-way flights
- **Round-trip flight search**: Search for the cheapest round-trip flights  
- **Advanced filtering**: Filter by destination country, airport, price, and departure times
- **Automatic retry logic**: Built with resilience in mind
- **Type-safe**: Full type safety with comprehensive domain models
- **Logging support**: SLF4J integration with Logback
- **Resource management**: Proper cleanup of HTTP connections

## Installation

The ryanair-client is a Gradle module within the flights-toolbox project. To use it:

```java
// Add to your build.gradle.kts
dependencies {
    implementation(project(":ryanair-client"))
}
```

## Quick Start

### Basic Usage

```java
// Create a client
RyanairClient client = new RyanairClient("EUR");

try {
    // Search for one-way flights
    List<Flight> flights = client.searchCheapestFlights(
        "DUB",                    // Departure airport (Dublin)
        "2024-02-01",            // Date from
        "2024-02-08",            // Date to
        "08:00",                 // Departure time from
        "18:00"                  // Departure time to
    );
    
    // Use the results
    for (Flight flight : flights) {
        System.out.println(flight);
    }
} finally {
    client.close();
}
```

### Search One-Way Flights

```java
RyanairClient client = new RyanairClient("EUR");

List<Flight> flights = client.searchCheapestFlights(
    "DUB",                // Departure airport
    "2024-02-01",        // Search from date
    "2024-02-08",        // Search to date
    "08:00",             // Departure time from
    "18:00"              // Departure time to
);

flights.forEach(flight -> {
    System.out.printf("%s -> %s | %s | €%.2f%n",
        flight.getOrigin(),
        flight.getDestination(),
        flight.getFlightNumber(),
        flight.getPrice());
});
```

### Search Round-Trip Flights

```java
List<Trip> trips = client.searchCheapestRoundTripFlights(
    "DUB",                    // Departure airport
    "2024-02-01",            // Outbound from
    "2024-02-08",            // Outbound to
    "2024-02-10",            // Return from
    "2024-02-17"             // Return to
);

trips.forEach(trip -> {
    Flight outbound = trip.getOutbound();
    Flight inbound = trip.getInbound();
    System.out.printf("Trip: %s -> %s, €%.2f%n",
        outbound.getOrigin() + "-" + outbound.getDestination(),
        inbound.getOrigin() + "-" + inbound.getDestination(),
        trip.getTotalPrice());
});
```

### Advanced Search with Filters

```java
SearchFilters filters = new SearchFilters()
    .destinationCountry("GB")                    // Filter by country code
    .destinationAirport("LHR")                   // Filter by airport
    .maxPrice(BigDecimal.valueOf(100))           // Max price in EUR
    .outboundDepartureTime("06:00", "09:00")    // Morning flights
    .addCustomParam("key", "value");             // Add custom params

List<Flight> flights = client.searchCheapestFlights(
    "DUB",
    "2024-02-01",
    "2024-02-08",
    "06:00",
    "09:00",
    filters
);
```

## API Documentation

### RyanairClient

Main client class for searching flights.

#### Constructors

```java
// Default client without currency preference
RyanairClient client = new RyanairClient();

// Client with currency preference
RyanairClient client = new RyanairClient("EUR");

// Client with custom OkHttpClient
RyanairClient client = new RyanairClient(customHttpClient, "EUR");
```

#### Methods

##### searchCheapestFlights()

Searches for one-way flights with basic parameters.

```java
List<Flight> searchCheapestFlights(
    String departureAirport,      // IATA code
    String dateFrom,              // ISO date format or string
    String dateTo,                // ISO date format or string
    String departureTimeFrom,     // HH:mm format
    String departureTimeTo        // HH:mm format
)
```

Also available with advanced filters:

```java
List<Flight> searchCheapestFlights(
    String departureAirport,
    String dateFrom,
    String dateTo,
    String departureTimeFrom,
    String departureTimeTo,
    SearchFilters filters         // Advanced options
)
```

##### searchCheapestRoundTripFlights()

Searches for round-trip flights.

```java
List<Trip> searchCheapestRoundTripFlights(
    String departureAirport,
    String outboundDateFrom,
    String outboundDateTo,
    String returnDateFrom,
    String returnDateTo
)
```

Also available with filters:

```java
List<Trip> searchCheapestRoundTripFlights(
    String departureAirport,
    String outboundDateFrom,
    String outboundDateTo,
    String returnDateFrom,
    String returnDateTo,
    SearchFilters filters
)
```

##### Other Methods

```java
// Get the number of API queries executed
long getNumQueries();

// Get the configured currency
Optional<String> getCurrency();

// Close the client and release resources
void close();
```

### SearchFilters

Builder-style class for advanced search options.

```java
SearchFilters filters = new SearchFilters()
    .destinationCountry("GB")                    // Country code
    .destinationAirport("LHR")                   // Airport IATA code
    .maxPrice(BigDecimal.valueOf(100))           // Maximum price
    .outboundDepartureTime("06:00", "18:00")    // Outbound time range
    .inboundDepartureTime("06:00", "18:00")     // Inbound time range
    .addCustomParam("key", "value")              // Custom parameters
    .addCustomParams(customMap);                 // Multiple custom params
```

### Flight Model

Represents a single flight.

```java
Flight flight = // ... from search result

flight.getOrigin();              // IATA code (e.g., "DUB")
flight.getOriginFull();          // Full name (e.g., "Dublin, Ireland")
flight.getDestination();         // IATA code
flight.getDestinationFull();     // Full name
flight.getDepartureTime();       // LocalDateTime
flight.getFlightNumber();        // Flight number (e.g., "FR 1234")
flight.getPrice();               // BigDecimal price
flight.getCurrency();            // Currency code (e.g., "EUR")
```

### Trip Model

Represents a round-trip (outbound + inbound flights).

```java
Trip trip = // ... from round-trip search

trip.getOutbound();              // Flight outbound
trip.getInbound();               // Flight return
trip.getTotalPrice();            // BigDecimal total price
```

## Dependencies

- **OkHttp 4.11.0**: HTTP client
- **Jackson 3 (FasterXML) 2.16.1**: JSON processing
- **SLF4J 2.0.11**: Logging API
- **Logback 1.4.14**: Logging implementation
- **JUnit 5**: Testing framework

## Error Handling

The client throws `RyanairException` for API errors:

```java
try {
    List<Flight> flights = client.searchCheapestFlights(...);
} catch (RyanairException e) {
    System.err.println("API Error: " + e.getMessage());
    e.printStackTrace();
}
```

## Best Practices

### 1. Resource Management

Always close the client to release HTTP connections:

```java
RyanairClient client = new RyanairClient("EUR");
try {
    // Use client
} finally {
    client.close();
}

// Or use try-with-resources if implementing AutoCloseable
```

### 2. Reuse Client Instance

Create one client instance and reuse it for multiple queries:

```java
RyanairClient client = new RyanairClient("EUR");

try {
    List<Flight> flights1 = client.searchCheapestFlights(...);
    List<Flight> flights2 = client.searchCheapestFlights(...);
    List<Trip> trips = client.searchCheapestRoundTripFlights(...);
    
    System.out.println("Total queries: " + client.getNumQueries());
} finally {
    client.close();
}
```

### 3. Date Formatting

Support multiple input formats:

```java
// ISO format strings
client.searchCheapestFlights("DUB", "2024-02-01", "2024-02-08", ...);

// LocalDate objects
LocalDate from = LocalDate.now();
LocalDate to = from.plusDays(7);
client.searchCheapestFlights("DUB", from.toString(), to.toString(), ...);
```

### 4. Exception Handling

Catch RyanairException for proper error handling:

```java
try {
    List<Flight> flights = client.searchCheapestFlights(...);
} catch (RyanairException e) {
    logger.error("Failed to search flights", e);
    // Handle error appropriately
}
```

## Testing

The project includes unit tests for models and client:

```bash
./gradlew ryanair-client:test
```

Test files:
- `RyanairClientTest.java`: Client configuration and builders tests
- `FlightTest.java`: Flight model tests
- `TripTest.java`: Trip model tests

Note: Integration tests with actual API calls are not included to avoid external dependencies.

## Project Structure

```
ryanair-client/
├── src/
│   ├── main/java/io/mkrzywanski/flights/ryanair/
│   │   ├── client/
│   │   │   ├── RyanairClient.java        # Main client
│   │   │   └── SearchFilters.java        # Filter builder
│   │   ├── model/
│   │   │   ├── Flight.java               # Flight domain model
│   │   │   ├── Trip.java                 # Trip domain model
│   │   │   ├── Airport.java              # Airport model
│   │   │   ├── Price.java                # Price model
│   │   │   └── api/
│   │   │       ├── FlightDto.java        # API DTO
│   │   │       ├── OneWayFaresResponse.java
│   │   │       └── RoundTripFaresResponse.java
│   │   └── exception/
│   │       └── RyanairException.java     # Custom exception
│   └── test/java/io/mkrzywanski/flights/ryanair/
│       ├── client/
│       │   └── RyanairClientTest.java
│       └── model/
│           ├── FlightTest.java
│           └── TripTest.java
└── build.gradle.kts                      # Module build configuration
```

## Logging Configuration

The client uses SLF4J with Logback. Configure logging in `logback.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <logger name="io.mkrzywanski.flights.ryanair" level="INFO"/>
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
    </root>
</configuration>
```

## Limitations

- Requires internet connection to access Ryanair API
- API rate limiting may apply
- Currency conversion is handled by Ryanair API
- Search results are based on available data from Ryanair

## Contributing

When contributing:

1. Follow Java coding standards
2. Add tests for new features
3. Maintain backwards compatibility
4. Update documentation

## License

[Your License Here]

## Support

For issues or questions, please check the main project repository.
