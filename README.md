# Aggregate Exposure Warning API

A Java API for monitoring and warning about aggregate exposure threshold crossings with intelligent duplicate warning suppression.

## Overview

This API monitors aggregate exposure values and triggers warnings when specific threshold conditions are met. It includes built-in tracking to prevent duplicate warnings from being raised for the same conditions.

## Features

- **Threshold Monitoring**: Automatically detects when exposure crosses predefined thresholds
- **Policy Change Tracking**: Special handling for policy change transactions with difference-based warnings
- **Duplicate Suppression**: Prevents the same warning from being raised multiple times
- **Flexible Implementation**: Interface-based design allows custom exposure data providers
- **Thread-Safe**: Concurrent-safe warning tracking
- **Detailed Warning Information**: Rich warning objects with timestamps and context

## Warning Conditions

### Threshold Crossing Warnings

The API triggers warnings when exposure crosses these thresholds:

| Previous Exposure Range | Threshold | Warning Key |
|------------------------|-----------|-------------|
| $2,499,999 - $2,999,999 | > $2,999,999 | THRESHOLD_2_5M_TO_3M |
| $2,999,999 - $3,499,999 | > $3,499,999 | THRESHOLD_3M_TO_3_5M |
| $3,499,999 - $3,999,999 | > $3,999,999 | THRESHOLD_3_5M_TO_4M |
| $3,999,999 - $4,999,999 | > $4,999,999 | THRESHOLD_4M_TO_5M |
| $4,999,999 - $7,499,999 | > $7,499,999 | THRESHOLD_5M_TO_7_5M |
| $7,499,999 - $9,999,999 | > $9,999,999 | THRESHOLD_7_5M_TO_10M |

### Policy Change Warnings

For `POLICY_CHANGE` transactions, additional warnings trigger when:

| Previous Exposure Range | Difference Threshold | Warning Key |
|------------------------|---------------------|-------------|
| $3,999,999 - $4,999,999 | > $500,000 | POLICY_CHANGE_4M_TO_5M |
| $4,999,999 - $7,499,999 | > $500,000 | POLICY_CHANGE_5M_TO_7_5M |
| $7,499,999 - $9,999,999 | > $500,000 | POLICY_CHANGE_7_5M_TO_10M |

## Quick Start

### 1. Implement ExposureDataProvider

```java
import com.exposure.warning.service.ExposureDataProvider;

public class MyExposureDataProvider implements ExposureDataProvider {

    @Override
    public long getAggregateExposure() {
        // Return current aggregate exposure
        // This could fetch from database, API, etc.
        return getCurrentExposureFromDatabase();
    }

    @Override
    public long getPreAggregateExposure() {
        // Return previous aggregate exposure
        return getPreviousExposureFromDatabase();
    }
}
```

### 2. Create the Service

```java
import com.exposure.warning.service.AggregateExposureWarningService;
import com.exposure.warning.service.AggregateExposureWarningServiceImpl;

ExposureDataProvider dataProvider = new MyExposureDataProvider();
AggregateExposureWarningService warningService =
    new AggregateExposureWarningServiceImpl(dataProvider);
```

### 3. Check for Warnings

```java
import com.exposure.warning.enums.TransactionType;
import com.exposure.warning.model.ExposureCheckResult;
import com.exposure.warning.model.ExposureWarning;

// Check warnings for a transaction
ExposureCheckResult result = warningService.checkExposureWarnings(
    TransactionType.POLICY_CHANGE
);

// Process the warnings
if (result.hasWarnings()) {
    for (ExposureWarning warning : result.getWarnings()) {
        System.out.println("WARNING: " + warning.getMessage());
        System.out.println("Key: " + warning.getWarningKey());
        System.out.println("Type: " + warning.getWarningType());

        // Log to your system, send notifications, etc.
        logWarning(warning);
    }
}

// Check if any warnings were suppressed (already raised before)
if (result.getSuppressedCount() > 0) {
    System.out.println("Suppressed " + result.getSuppressedCount() +
                      " duplicate warning(s)");
}
```

### 4. Using Custom Exposure Values

```java
// Check warnings with specific exposure values
ExposureCheckResult result = warningService.checkExposureWarnings(
    2_800_000,  // previous exposure
    3_200_000,  // current exposure
    TransactionType.POLICY_CHANGE
);
```

## API Reference

### AggregateExposureWarningService

Main service interface for checking exposure warnings.

#### Methods

- `ExposureCheckResult checkExposureWarnings(TransactionType transactionType)`
  - Checks warnings using the configured ExposureDataProvider

- `ExposureCheckResult checkExposureWarnings(long previousExposure, long currentExposure, TransactionType transactionType)`
  - Checks warnings with custom exposure values

- `void clearWarning(String warningKey)`
  - Clears a specific warning, allowing it to be raised again

- `void clearAllWarnings()`
  - Clears all tracked warnings

- `WarningTracker getWarningTracker()`
  - Returns the warning tracker instance

### ExposureCheckResult

Result object containing warnings and suppressed warning information.

#### Methods

- `List<ExposureWarning> getWarnings()` - Get list of triggered warnings
- `List<String> getSuppressedWarningKeys()` - Get list of suppressed warning keys
- `boolean hasWarnings()` - Check if any warnings were triggered
- `int getWarningCount()` - Get count of warnings
- `int getSuppressedCount()` - Get count of suppressed warnings

### ExposureWarning

Detailed warning information.

#### Fields

- `String warningKey` - Unique identifier for the warning
- `WarningType warningType` - Type of warning
- `String message` - Human-readable warning message
- `long previousExposure` - Previous exposure value
- `long currentExposure` - Current exposure value
- `long difference` - Absolute difference between exposures
- `LocalDateTime timestamp` - When the warning was created

## Advanced Usage

### Custom Warning Tracker

Implement your own `WarningTracker` for persistent storage:

```java
import com.exposure.warning.service.WarningTracker;

public class DatabaseWarningTracker implements WarningTracker {
    // Implement methods to store warnings in database
    // This allows warnings to persist across application restarts
}

// Use it
AggregateExposureWarningService service =
    new AggregateExposureWarningServiceImpl(
        dataProvider,
        new DatabaseWarningTracker()
    );
```

### Managing Warning State

```java
// Clear a specific warning to allow it to be raised again
warningService.clearWarning("THRESHOLD_3M_TO_3_5M_PREV_3200000_CURR_3600000");

// Clear all warnings (useful for testing or periodic resets)
warningService.clearAllWarnings();

// Get all raised warning keys
Set<String> raisedWarnings = warningService.getWarningTracker().getRaisedWarnings();
```

## Building the Project

```bash
# Build with Maven
mvn clean install

# Run the example
mvn exec:java -Dexec.mainClass="com.exposure.warning.example.ExampleUsage"
```

## Requirements

- Java 11 or higher
- Maven 3.6 or higher

## Project Structure

```
src/main/java/com/exposure/warning/
├── enums/
│   ├── TransactionType.java
│   └── WarningType.java
├── model/
│   ├── ExposureCheckResult.java
│   └── ExposureWarning.java
├── service/
│   ├── AggregateExposureWarningService.java
│   ├── AggregateExposureWarningServiceImpl.java
│   ├── ExposureDataProvider.java
│   ├── InMemoryWarningTracker.java
│   └── WarningTracker.java
└── example/
    └── ExampleUsage.java
```

## License

[Specify your license here]

## Contributing

[Add contribution guidelines if applicable]
