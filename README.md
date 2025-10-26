# DJIA Stock Price Tracker

A Java Gradle application that tracks Dow Jones Industrial Average (DJIA) stock prices in real-time by querying Yahoo Finance API every 5 seconds.

## Features

- **Real-time Price Tracking**: Fetches DJIA (^DJI) stock prices every 5 seconds
- **Thread-Safe Queue**: Stores up to 1,000 price samples using `ArrayBlockingQueue`
- **Concurrent Programming**: Uses `ScheduledExecutorService` for periodic fetching
- **Error Handling**: Gracefully handles API failures and rate limiting (HTTP 429)
- **Graceful Shutdown**: Ctrl+C handler displays comprehensive statistics on exit
- **Statistics**: Tracks min/max prices, price changes, and success/failure rates

## Requirements

- Java 17
- Gradle 8.x (included via wrapper)

## Project Structure

```
tryciti/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   └── java/
│   │   │       └── tryciti/
│   │   │           ├── App.java           # Main application
│   │   │           └── PriceSample.java   # Data model
│   │   └── test/
│   │       └── java/
│   │           └── tryciti/
│   │               └── AppTest.java       # Test class
│   └── build.gradle                       # Build configuration
├── gradle/                                # Gradle wrapper files
├── gradlew                                # Gradle wrapper script (Unix)
├── gradlew.bat                            # Gradle wrapper script (Windows)
└── settings.gradle                        # Project settings
```

## Dependencies

- **Yahoo Finance API**: `com.yahoofinance-api:YahooFinanceAPI:3.17.0`
- **JUnit Jupiter**: Testing framework
- **Guava**: Google core libraries

## Building the Application

```bash
./gradlew build
```

This will:
- Download dependencies
- Compile the source code
- Run tests
- Create executable JAR files

## Running the Application

### Mock Mode (Recommended for Testing)

Due to Yahoo Finance rate limiting (HTTP 429 errors), use mock mode for testing:

```bash
./gradlew run --args="--mock"
```

This generates realistic simulated DJIA prices that fluctuate around $39,250.

### Live Mode (Yahoo Finance API)

```bash
./gradlew run
```

**Note**: Yahoo Finance may rate-limit requests. If you see HTTP 429 errors, use mock mode instead.

Or using the built JAR:

```bash
# Mock mode
java -cp app/build/libs/app.jar tryciti.App --mock

# Live mode
java -cp app/build/libs/app.jar tryciti.App
```

## Usage

Once started, the application will:

1. Display a startup banner with configuration details
2. Begin fetching DJIA prices every 5 seconds
3. Print each price sample to console with queue size
4. Continue running until you press **Ctrl+C**

### Sample Output (Mock Mode)

```
[INFO] Running in MOCK mode - using simulated price data

========================================
DJIA Stock Price Tracker Started
========================================
Mode: MOCK (Test Data)
Ticker: ^DJI
Fetch Interval: 5 seconds
Queue Capacity: 1000
Press Ctrl+C to stop and view statistics
========================================

PriceSample{time=2025-10-26 02:30:15, price=39250.50} | Queue size: 1
PriceSample{time=2025-10-26 02:30:20, price=39255.25} | Queue size: 2
PriceSample{time=2025-10-26 02:30:25, price=39248.75} | Queue size: 3
...
```

### Statistics on Exit (Ctrl+C)

When you stop the application, it displays comprehensive statistics:

```
========================================
SESSION STATISTICS
========================================
Total Samples Collected: 120
Successful Fetches: 118
Failed Fetches: 2
Final Queue Size: 120

Price Statistics:
  First Price: $39250.50
  Min Price: $39210.25
  Max Price: $39305.75
  Last Price: $39280.00
  Change: $29.50 (0.0752%)

Runtime: 10m 0s
========================================
```

## Architecture

### Key Components

1. **App.java**: Main application class
   - Manages `ScheduledExecutorService` for periodic tasks
   - Maintains `BlockingQueue<PriceSample>` for thread-safe storage
   - Implements shutdown hook for graceful termination
   - Tracks statistics using atomic variables
   - Supports both live Yahoo Finance and mock data modes

2. **PriceSample.java**: Immutable record class
   - Stores timestamp (`Instant`) and price (`BigDecimal`)
   - Provides formatted `toString()` output

3. **MockPriceGenerator.java**: Mock data generator
   - Generates realistic DJIA price movements
   - Uses random walk algorithm with bounded variance
   - Perfect for testing without API rate limits

### Thread Safety

- `BlockingQueue` (ArrayBlockingQueue): Thread-safe queue operations
- `AtomicInteger/AtomicLong`: Thread-safe counters
- `volatile` fields: Ensures visibility across threads
- `synchronized` block: Protects min/max price updates

### Error Handling

The application handles various error scenarios:

- **Null responses**: When Yahoo Finance returns null data
- **Rate limiting (HTTP 429)**: Detected and logged with recommendations
- **Network failures**: IOException handling with descriptive messages
- **Unexpected errors**: Catch-all exception handler

## Important Notes

### Yahoo Finance API Limitations

Yahoo Finance frequently returns HTTP 429 (Too Many Requests) errors due to rate limiting. **Solution**: Use mock mode for testing and development:

```bash
./gradlew run --args="--mock"
```

If using live mode and encountering rate limiting:
- The application will continue running and retry on the next interval
- Error messages will be logged to console
- Consider switching to mock mode or increasing the fetch interval

### Queue Management

- Maximum capacity: 1,000 samples
- When full: Oldest entry is removed before adding new one
- All operations are thread-safe

## Troubleshooting

### Build Issues

If the build fails, ensure:
- Java 17 is installed: `java -version`
- Internet connection is available (for downloading dependencies)

### Runtime Issues

**Problem**: Rate limiting errors (HTTP 429)
- **Solution**: This is expected behavior from Yahoo Finance. The app will continue running and retry.

**Problem**: No data returned
- **Solution**: Market may be closed, or Yahoo Finance API may be temporarily unavailable.

## Development

### Adding Tests

Add test methods to `AppTest.java`:

```java
@Test
void testPriceSample() {
    // Your test code here
}
```

### Modifying Configuration

Edit constants in `App.java`:
- `TICKER`: Change stock symbol (default: "^DJI")
- `QUEUE_CAPACITY`: Adjust queue size (default: 1000)
- `FETCH_INTERVAL_SECONDS`: Change fetch frequency (default: 5)

## License

This project is provided as-is for educational and demonstration purposes.

## Author

Built with Java 17 and Gradle 8.x
