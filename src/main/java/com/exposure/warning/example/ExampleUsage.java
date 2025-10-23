package com.exposure.warning.example;

import com.exposure.warning.enums.TransactionType;
import com.exposure.warning.model.ExposureCheckResult;
import com.exposure.warning.model.ExposureWarning;
import com.exposure.warning.service.AggregateExposureWarningService;
import com.exposure.warning.service.AggregateExposureWarningServiceImpl;
import com.exposure.warning.service.ExposureDataProvider;

/**
 * Example usage of the Aggregate Exposure Warning API
 */
public class ExampleUsage {

    public static void main(String[] args) {
        // Example 1: Using custom ExposureDataProvider implementation
        ExposureDataProvider dataProvider = new ExposureDataProvider() {
            @Override
            public long getAggregateExposure() {
                // This would typically fetch from a database or external service
                return 3_500_000; // $3.5M
            }

            @Override
            public long getPreAggregateExposure() {
                // This would typically fetch from a database or external service
                return 2_800_000; // $2.8M
            }
        };

        // Create the service
        AggregateExposureWarningService warningService =
            new AggregateExposureWarningServiceImpl(dataProvider);

        // Check for warnings on a policy change
        ExposureCheckResult result = warningService.checkExposureWarnings(TransactionType.POLICY_CHANGE);

        // Process the results
        if (result.hasWarnings()) {
            System.out.println("Warnings triggered:");
            for (ExposureWarning warning : result.getWarnings()) {
                System.out.println("  - " + warning.getMessage());
                System.out.println("    Key: " + warning.getWarningKey());
                System.out.println("    Type: " + warning.getWarningType());
            }
        } else {
            System.out.println("No warnings triggered.");
        }

        if (result.getSuppressedCount() > 0) {
            System.out.println("\nSuppressed warnings (already raised): " + result.getSuppressedCount());
        }

        System.out.println("\n--- Example 2: Checking same condition again (should be suppressed) ---\n");

        // Check again - this should suppress the warning since it was already raised
        ExposureCheckResult result2 = warningService.checkExposureWarnings(TransactionType.POLICY_CHANGE);

        if (result2.hasWarnings()) {
            System.out.println("New warnings: " + result2.getWarningCount());
        } else {
            System.out.println("No new warnings.");
        }

        if (result2.getSuppressedCount() > 0) {
            System.out.println("Suppressed warnings: " + result2.getSuppressedCount());
            for (String key : result2.getSuppressedWarningKeys()) {
                System.out.println("  - " + key);
            }
        }

        System.out.println("\n--- Example 3: Using custom exposure values ---\n");

        // Check with custom values
        ExposureCheckResult result3 = warningService.checkExposureWarnings(
            5_200_000,  // previous: $5.2M
            8_000_000,  // current: $8M
            TransactionType.POLICY_CHANGE
        );

        if (result3.hasWarnings()) {
            System.out.println("Warnings triggered:");
            for (ExposureWarning warning : result3.getWarnings()) {
                System.out.println("  - " + warning.getMessage());
            }
        }

        System.out.println("\n--- Example 4: Clearing warnings ---\n");

        // Clear all warnings to allow them to be raised again
        warningService.clearAllWarnings();
        System.out.println("All warnings cleared.");

        // Now the first check should trigger warnings again
        ExposureCheckResult result4 = warningService.checkExposureWarnings(TransactionType.POLICY_CHANGE);
        System.out.println("After clearing - New warnings: " + result4.getWarningCount());
        System.out.println("After clearing - Suppressed warnings: " + result4.getSuppressedCount());
    }
}
