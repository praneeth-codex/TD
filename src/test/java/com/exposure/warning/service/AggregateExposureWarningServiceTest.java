package com.exposure.warning.service;

import com.exposure.warning.enums.TransactionType;
import com.exposure.warning.model.ExposureCheckResult;
import com.exposure.warning.model.ExposureWarning;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AggregateExposureWarningService
 */
class AggregateExposureWarningServiceTest {

    private AggregateExposureWarningService warningService;
    private TestExposureDataProvider dataProvider;

    @BeforeEach
    void setUp() {
        dataProvider = new TestExposureDataProvider();
        warningService = new AggregateExposureWarningServiceImpl(dataProvider);
    }

    @Test
    void testThreshold_2_5M_to_3M_triggered() {
        // Previous exposure in range (2.5M, 3M], current > 3M
        ExposureCheckResult result = warningService.checkExposureWarnings(
            2_800_000,
            3_100_000,
            TransactionType.NEW_POLICY
        );

        assertTrue(result.hasWarnings(), "Warning should be triggered");
        assertEquals(1, result.getWarningCount(), "Should have 1 warning");
        assertEquals(0, result.getSuppressedCount(), "No warnings should be suppressed");

        ExposureWarning warning = result.getWarnings().get(0);
        assertTrue(warning.getMessage().contains("Threshold crossed"));
    }

    @Test
    void testThreshold_3M_to_3_5M_triggered() {
        ExposureCheckResult result = warningService.checkExposureWarnings(
            3_200_000,
            3_600_000,
            TransactionType.NEW_POLICY
        );

        assertTrue(result.hasWarnings());
        assertEquals(1, result.getWarningCount());
    }

    @Test
    void testThreshold_notTriggered_whenBelowThreshold() {
        // Previous in range but current doesn't exceed threshold
        ExposureCheckResult result = warningService.checkExposureWarnings(
            2_800_000,
            2_900_000,  // Still below 3M threshold
            TransactionType.NEW_POLICY
        );

        assertFalse(result.hasWarnings(), "No warning should be triggered");
        assertEquals(0, result.getWarningCount());
    }

    @Test
    void testThreshold_notTriggered_whenPreviousOutOfRange() {
        // Previous not in range
        ExposureCheckResult result = warningService.checkExposureWarnings(
            2_400_000,  // Below 2.5M
            3_100_000,
            TransactionType.NEW_POLICY
        );

        assertFalse(result.hasWarnings(), "No warning should be triggered");
    }

    @Test
    void testPolicyChange_4M_to_5M_withLargeDifference() {
        // Previous in range (4M, 5M], difference > 500K, policy change
        ExposureCheckResult result = warningService.checkExposureWarnings(
            4_500_000,
            5_100_000,  // Difference = 600K
            TransactionType.POLICY_CHANGE
        );

        assertTrue(result.hasWarnings());
        assertEquals(1, result.getWarningCount());

        ExposureWarning warning = result.getWarnings().get(0);
        assertTrue(warning.getMessage().contains("Policy change warning"));
        assertEquals(600_000, warning.getDifference());
    }

    @Test
    void testPolicyChange_notTriggered_whenDifferenceTooSmall() {
        ExposureCheckResult result = warningService.checkExposureWarnings(
            4_500_000,
            4_900_000,  // Difference = 400K (below 500K threshold)
            TransactionType.POLICY_CHANGE
        );

        assertFalse(result.hasWarnings());
    }

    @Test
    void testPolicyChange_notTriggered_whenNotPolicyChange() {
        ExposureCheckResult result = warningService.checkExposureWarnings(
            4_500_000,
            5_100_000,  // Difference = 600K
            TransactionType.NEW_POLICY  // Not a policy change
        );

        // Should not trigger policy change warning, but might trigger threshold warning
        // Filter for policy change warnings only
        long policyChangeWarnings = result.getWarnings().stream()
            .filter(w -> w.getWarningType().isPolicyChangeWarning())
            .count();

        assertEquals(0, policyChangeWarnings, "Policy change warning should not trigger");
    }

    @Test
    void testMultipleThresholds_5M_to_7_5M() {
        ExposureCheckResult result = warningService.checkExposureWarnings(
            6_000_000,
            8_000_000,
            TransactionType.POLICY_CHANGE
        );

        assertTrue(result.hasWarnings());
        // Should trigger both threshold and policy change warnings
        assertTrue(result.getWarningCount() >= 1);
    }

    @Test
    void testWarningDuplication_suppressed() {
        long previous = 2_800_000;
        long current = 3_100_000;

        // First check - should trigger warning
        ExposureCheckResult result1 = warningService.checkExposureWarnings(
            previous, current, TransactionType.NEW_POLICY
        );

        assertTrue(result1.hasWarnings());
        assertEquals(1, result1.getWarningCount());
        assertEquals(0, result1.getSuppressedCount());

        // Second check with same values - should be suppressed
        ExposureCheckResult result2 = warningService.checkExposureWarnings(
            previous, current, TransactionType.NEW_POLICY
        );

        assertFalse(result2.hasWarnings(), "No new warnings should be triggered");
        assertEquals(0, result2.getWarningCount());
        assertEquals(1, result2.getSuppressedCount(), "Warning should be suppressed");
    }

    @Test
    void testClearWarning_allowsRaisingAgain() {
        long previous = 2_800_000;
        long current = 3_100_000;

        // First check
        ExposureCheckResult result1 = warningService.checkExposureWarnings(
            previous, current, TransactionType.NEW_POLICY
        );
        assertTrue(result1.hasWarnings());

        String warningKey = result1.getWarnings().get(0).getWarningKey();

        // Second check - suppressed
        ExposureCheckResult result2 = warningService.checkExposureWarnings(
            previous, current, TransactionType.NEW_POLICY
        );
        assertFalse(result2.hasWarnings());

        // Clear the warning
        warningService.clearWarning(warningKey);

        // Third check - should trigger again
        ExposureCheckResult result3 = warningService.checkExposureWarnings(
            previous, current, TransactionType.NEW_POLICY
        );
        assertTrue(result3.hasWarnings(), "Warning should trigger after clearing");
    }

    @Test
    void testClearAllWarnings() {
        // Trigger multiple warnings
        warningService.checkExposureWarnings(2_800_000, 3_100_000, TransactionType.NEW_POLICY);
        warningService.checkExposureWarnings(3_200_000, 3_600_000, TransactionType.NEW_POLICY);

        // Verify suppression
        ExposureCheckResult suppressed = warningService.checkExposureWarnings(
            2_800_000, 3_100_000, TransactionType.NEW_POLICY
        );
        assertTrue(suppressed.getSuppressedCount() > 0);

        // Clear all
        warningService.clearAllWarnings();

        // Check again - should trigger
        ExposureCheckResult result = warningService.checkExposureWarnings(
            2_800_000, 3_100_000, TransactionType.NEW_POLICY
        );
        assertTrue(result.hasWarnings());
    }

    @Test
    void testUsingDataProvider() {
        dataProvider.setPreAggregateExposure(2_800_000);
        dataProvider.setAggregateExposure(3_100_000);

        ExposureCheckResult result = warningService.checkExposureWarnings(
            TransactionType.NEW_POLICY
        );

        assertTrue(result.hasWarnings());
    }

    @Test
    void testWarningDetails() {
        ExposureCheckResult result = warningService.checkExposureWarnings(
            2_800_000,
            3_100_000,
            TransactionType.NEW_POLICY
        );

        ExposureWarning warning = result.getWarnings().get(0);

        assertNotNull(warning.getWarningKey());
        assertNotNull(warning.getWarningType());
        assertNotNull(warning.getMessage());
        assertEquals(2_800_000, warning.getPreviousExposure());
        assertEquals(3_100_000, warning.getCurrentExposure());
        assertEquals(300_000, warning.getDifference());
        assertNotNull(warning.getTimestamp());
    }

    @Test
    void testNullDataProvider_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
            new AggregateExposureWarningServiceImpl(null)
        );
    }

    /**
     * Test implementation of ExposureDataProvider
     */
    private static class TestExposureDataProvider implements ExposureDataProvider {
        private long aggregateExposure;
        private long preAggregateExposure;

        @Override
        public long getAggregateExposure() {
            return aggregateExposure;
        }

        @Override
        public long getPreAggregateExposure() {
            return preAggregateExposure;
        }

        public void setAggregateExposure(long aggregateExposure) {
            this.aggregateExposure = aggregateExposure;
        }

        public void setPreAggregateExposure(long preAggregateExposure) {
            this.preAggregateExposure = preAggregateExposure;
        }
    }
}
