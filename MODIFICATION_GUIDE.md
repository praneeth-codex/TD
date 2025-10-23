# How to Modify the Aggregate Exposure Warning API

This guide shows you how to customize and extend the API for different scenarios.

---

## 📋 Table of Contents

1. [Adding New Threshold Ranges](#1-adding-new-threshold-ranges)
2. [Changing Existing Thresholds](#2-changing-existing-thresholds)
3. [Modifying Warning Messages](#3-modifying-warning-messages)
4. [Adding New Transaction Types](#4-adding-new-transaction-types)
5. [Implementing Persistent Warning Storage](#5-implementing-persistent-warning-storage)
6. [Customizing Warning Logic](#6-customizing-warning-logic)
7. [Testing Your Changes](#7-testing-your-changes)
8. [Committing Changes](#8-committing-changes)

---

## 1. Adding New Threshold Ranges

**Example:** Add a new threshold for $10M to $15M

### Step 1: Update `WarningType.java` enum

**File:** `src/main/java/com/exposure/warning/enums/WarningType.java`

```java
public enum WarningType {
    // ... existing thresholds ...
    THRESHOLD_7_5M_TO_10M("THRESHOLD_7_5M_TO_10M", 7_499_999, 9_999_999, 9_999_999),

    // ADD NEW THRESHOLD HERE:
    THRESHOLD_10M_TO_15M("THRESHOLD_10M_TO_15M", 9_999_999, 14_999_999, 14_999_999),

    // Policy change warnings...
    POLICY_CHANGE_4M_TO_5M("POLICY_CHANGE_4M_TO_5M", 3_999_999, 4_999_999, 500_000),
    // ...
}
```

**Parameters explained:**
- First parameter: Unique key string
- Second parameter: Lower bound (previous exposure must be > this)
- Third parameter: Upper bound (previous exposure must be <= this)
- Fourth parameter: Threshold (current exposure must be > this)

### Step 2: Update the service implementation

**File:** `src/main/java/com/exposure/warning/service/AggregateExposureWarningServiceImpl.java`

Find the `checkThresholdWarnings` method and add:

```java
private void checkThresholdWarnings(long previousExposure, long currentExposure,
                                   List<ExposureWarning> warnings,
                                   List<String> suppressedWarningKeys) {
    // ... existing checks ...
    checkThresholdCondition(WarningType.THRESHOLD_7_5M_TO_10M, previousExposure, currentExposure,
            warnings, suppressedWarningKeys);

    // ADD THIS LINE:
    checkThresholdCondition(WarningType.THRESHOLD_10M_TO_15M, previousExposure, currentExposure,
            warnings, suppressedWarningKeys);
}
```

---

## 2. Changing Existing Thresholds

**Example:** Change the $2.5M-$3M threshold to $2M-$3M

### Modify the enum in `WarningType.java`:

```java
// BEFORE:
THRESHOLD_2_5M_TO_3M("THRESHOLD_2_5M_TO_3M", 2_499_999, 2_999_999, 2_999_999),

// AFTER:
THRESHOLD_2M_TO_3M("THRESHOLD_2M_TO_3M", 1_999_999, 2_999_999, 2_999_999),
```

**Important:** If you change the enum name, you must also update the reference in `AggregateExposureWarningServiceImpl.java`

---

## 3. Modifying Warning Messages

### Option A: Change the message format

**File:** `src/main/java/com/exposure/warning/service/AggregateExposureWarningServiceImpl.java`

Find the `generateWarningMessage` method (around line 180):

```java
private String generateWarningMessage(WarningType warningType, long previousExposure, long currentExposure) {
    long difference = Math.abs(currentExposure - previousExposure);

    if (warningType.isPolicyChangeWarning()) {
        // CUSTOMIZE THIS MESSAGE:
        return String.format(
            "⚠️ POLICY CHANGE ALERT: Exposure jumped by $%,d! Previous: $%,d → Current: $%,d",
            difference, previousExposure, currentExposure
        );
    } else {
        // CUSTOMIZE THIS MESSAGE:
        return String.format(
            "🚨 THRESHOLD BREACH: Exposure increased from $%,d to $%,d",
            previousExposure, currentExposure
        );
    }
}
```

### Option B: Add custom messages per warning type

```java
private String generateWarningMessage(WarningType warningType, long previousExposure, long currentExposure) {
    long difference = Math.abs(currentExposure - previousExposure);

    switch (warningType) {
        case THRESHOLD_2_5M_TO_3M:
            return "Small business threshold exceeded";
        case THRESHOLD_10M_TO_15M:
            return "Large enterprise threshold exceeded";
        default:
            return String.format("Exposure changed from $%,d to $%,d",
                previousExposure, currentExposure);
    }
}
```

---

## 4. Adding New Transaction Types

**Example:** Add a "CANCELLATION" transaction type with special handling

### Step 1: Add to `TransactionType.java` enum

**File:** `src/main/java/com/exposure/warning/enums/TransactionType.java`

```java
public enum TransactionType {
    POLICY_CHANGE,
    NEW_POLICY,
    RENEWAL,
    ENDORSEMENT,
    CANCELLATION,      // ADD THIS
    REINSTATEMENT      // ADD THIS TOO IF NEEDED
}
```

### Step 2: Add cancellation-specific warnings to `WarningType.java`

```java
// In WarningType enum, add:
CANCELLATION_HIGH_VALUE("CANCELLATION_HIGH_VALUE", 5_000_000, 10_000_000, 0);

// Update isPolicyChangeWarning method or create new method:
public boolean isCancellationWarning() {
    return this == CANCELLATION_HIGH_VALUE;
}
```

### Step 3: Update the service to handle cancellations

**File:** `AggregateExposureWarningServiceImpl.java`

In the `checkExposureWarnings` method:

```java
@Override
public ExposureCheckResult checkExposureWarnings(long previousExposure, long currentExposure,
                                                  TransactionType transactionType) {
    List<ExposureWarning> warnings = new ArrayList<>();
    List<String> suppressedWarningKeys = new ArrayList<>();

    // Existing threshold checks
    checkThresholdWarnings(previousExposure, currentExposure, warnings, suppressedWarningKeys);

    // Existing policy change checks
    if (transactionType == TransactionType.POLICY_CHANGE) {
        checkPolicyChangeWarnings(previousExposure, currentExposure, warnings, suppressedWarningKeys);
    }

    // ADD NEW CANCELLATION CHECKS:
    if (transactionType == TransactionType.CANCELLATION) {
        checkCancellationWarnings(previousExposure, currentExposure, warnings, suppressedWarningKeys);
    }

    return new ExposureCheckResult(warnings, suppressedWarningKeys);
}

// ADD THIS NEW METHOD:
private void checkCancellationWarnings(long previousExposure, long currentExposure,
                                      List<ExposureWarning> warnings,
                                      List<String> suppressedWarningKeys) {
    if (previousExposure > 5_000_000) {
        String warningKey = "CANCELLATION_HIGH_VALUE_" + previousExposure;
        if (!warningTracker.hasWarningBeenRaised(warningKey)) {
            ExposureWarning warning = new ExposureWarning.Builder()
                .warningKey(warningKey)
                .message("High value policy cancellation: $" + previousExposure)
                .previousExposure(previousExposure)
                .currentExposure(currentExposure)
                .build();
            warnings.add(warning);
            warningTracker.markWarningAsRaised(warningKey);
        } else {
            suppressedWarningKeys.add(warningKey);
        }
    }
}
```

---

## 5. Implementing Persistent Warning Storage

By default, warnings are stored in memory. To persist them (e.g., in a database):

### Step 1: Create a database-backed tracker

**File:** `src/main/java/com/exposure/warning/service/DatabaseWarningTracker.java` (NEW FILE)

```java
package com.exposure.warning.service;

import java.util.Set;
import java.util.HashSet;

public class DatabaseWarningTracker implements WarningTracker {

    // Your database connection/repository
    private final WarningRepository warningRepository;

    public DatabaseWarningTracker(WarningRepository warningRepository) {
        this.warningRepository = warningRepository;
    }

    @Override
    public boolean hasWarningBeenRaised(String warningKey) {
        return warningRepository.existsByKey(warningKey);
    }

    @Override
    public void markWarningAsRaised(String warningKey) {
        warningRepository.save(warningKey, System.currentTimeMillis());
    }

    @Override
    public void clearWarning(String warningKey) {
        warningRepository.deleteByKey(warningKey);
    }

    @Override
    public void clearAllWarnings() {
        warningRepository.deleteAll();
    }

    @Override
    public Set<String> getRaisedWarnings() {
        return warningRepository.findAllKeys();
    }
}
```

### Step 2: Use it when creating the service

```java
// Instead of using default InMemoryWarningTracker:
WarningTracker tracker = new DatabaseWarningTracker(myWarningRepository);
AggregateExposureWarningService service =
    new AggregateExposureWarningServiceImpl(dataProvider, tracker);
```

---

## 6. Customizing Warning Logic

### Example: Add a "velocity" check (rate of change over time)

**File:** `AggregateExposureWarningServiceImpl.java`

Add a new method:

```java
private void checkVelocityWarnings(long previousExposure, long currentExposure,
                                   long timeElapsedHours,
                                   List<ExposureWarning> warnings,
                                   List<String> suppressedWarningKeys) {
    long difference = Math.abs(currentExposure - previousExposure);
    double changePerHour = (double) difference / timeElapsedHours;

    // If exposure is increasing at more than $100K per hour
    if (changePerHour > 100_000) {
        String warningKey = "VELOCITY_WARNING_" + System.currentTimeMillis();

        if (!warningTracker.hasWarningBeenRaised(warningKey)) {
            ExposureWarning warning = new ExposureWarning.Builder()
                .warningKey(warningKey)
                .message(String.format("Rapid exposure increase: $%,.0f per hour", changePerHour))
                .previousExposure(previousExposure)
                .currentExposure(currentExposure)
                .difference(difference)
                .build();
            warnings.add(warning);
            warningTracker.markWarningAsRaised(warningKey);
        }
    }
}
```

Then add it to the main check method:

```java
@Override
public ExposureCheckResult checkExposureWarnings(long previousExposure, long currentExposure,
                                                  TransactionType transactionType) {
    // ... existing code ...

    // Add velocity check
    long timeElapsed = calculateTimeElapsed(); // Implement this
    checkVelocityWarnings(previousExposure, currentExposure, timeElapsed, warnings, suppressedWarningKeys);

    return new ExposureCheckResult(warnings, suppressedWarningKeys);
}
```

---

## 7. Testing Your Changes

### Step 1: Update existing tests

**File:** `src/test/java/com/exposure/warning/service/AggregateExposureWarningServiceTest.java`

Add tests for your new functionality:

```java
@Test
void testNewThreshold_10M_to_15M_triggered() {
    ExposureCheckResult result = warningService.checkExposureWarnings(
        12_000_000,  // Previous: $12M
        16_000_000,  // Current: $16M
        TransactionType.NEW_POLICY
    );

    assertTrue(result.hasWarnings(), "Warning should be triggered");
    assertEquals(1, result.getWarningCount());
}

@Test
void testCancellationWarning() {
    ExposureCheckResult result = warningService.checkExposureWarnings(
        6_000_000,
        0,
        TransactionType.CANCELLATION
    );

    assertTrue(result.hasWarnings());
    assertTrue(result.getWarnings().get(0).getMessage().contains("cancellation"));
}
```

### Step 2: Run tests

```bash
mvn test
```

### Step 3: Run the example to verify

```bash
mvn exec:java -Dexec.mainClass="com.exposure.warning.example.ExampleUsage"
```

---

## 8. Committing Changes

After making modifications:

```bash
# Check what changed
git status
git diff

# Stage your changes
git add src/main/java/com/exposure/warning/

# Commit with a descriptive message
git commit -m "Add $10M-$15M threshold and cancellation warnings"

# Push to your branch
git push
```

---

## 🎯 Quick Modification Checklist

When adding a new threshold:
- [ ] Add enum value to `WarningType.java`
- [ ] Add check call in `checkThresholdWarnings()` method
- [ ] Update `README.md` documentation table
- [ ] Add unit test for the new threshold
- [ ] Run `mvn test` to verify
- [ ] Commit and push changes

When adding a new transaction type:
- [ ] Add enum value to `TransactionType.java`
- [ ] Add warning type(s) to `WarningType.java` if needed
- [ ] Add check method (e.g., `checkCancellationWarnings()`)
- [ ] Call the check method in `checkExposureWarnings()`
- [ ] Add unit tests
- [ ] Update documentation

---

## 📚 Key Files Reference

| File | Purpose | When to Modify |
|------|---------|----------------|
| `WarningType.java` | Defines all warning types and thresholds | Adding/changing thresholds |
| `TransactionType.java` | Defines transaction types | Adding new transaction types |
| `AggregateExposureWarningServiceImpl.java` | Core warning logic | Changing warning behavior |
| `ExposureWarning.java` | Warning data model | Adding warning metadata |
| `WarningTracker.java` | Warning persistence interface | Custom storage implementation |
| `AggregateExposureWarningServiceTest.java` | Unit tests | Testing changes |

---

## 💡 Pro Tips

1. **Always test after modifications** - Run `mvn test` before committing
2. **Keep enum order consistent** - Group thresholds and policy changes separately
3. **Use descriptive warning keys** - They help with debugging and suppression
4. **Document complex logic** - Add comments explaining why thresholds exist
5. **Consider backwards compatibility** - Changing enum names breaks existing tracking

---

## 🆘 Need Help?

If you need help with a specific modification not covered here, let me know what you want to change!
