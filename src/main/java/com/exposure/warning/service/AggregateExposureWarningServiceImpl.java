package com.exposure.warning.service;

import com.exposure.warning.enums.TransactionType;
import com.exposure.warning.enums.WarningType;
import com.exposure.warning.model.ExposureCheckResult;
import com.exposure.warning.model.ExposureWarning;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of AggregateExposureWarningService
 * Checks various threshold conditions and raises warnings when exposure crosses specific boundaries
 */
public class AggregateExposureWarningServiceImpl implements AggregateExposureWarningService {

    private final ExposureDataProvider exposureDataProvider;
    private final WarningTracker warningTracker;

    /**
     * Constructor with custom warning tracker
     *
     * @param exposureDataProvider provider for exposure data
     * @param warningTracker tracker for managing raised warnings
     */
    public AggregateExposureWarningServiceImpl(ExposureDataProvider exposureDataProvider,
                                               WarningTracker warningTracker) {
        if (exposureDataProvider == null) {
            throw new IllegalArgumentException("ExposureDataProvider cannot be null");
        }
        if (warningTracker == null) {
            throw new IllegalArgumentException("WarningTracker cannot be null");
        }
        this.exposureDataProvider = exposureDataProvider;
        this.warningTracker = warningTracker;
    }

    /**
     * Constructor with default in-memory warning tracker
     *
     * @param exposureDataProvider provider for exposure data
     */
    public AggregateExposureWarningServiceImpl(ExposureDataProvider exposureDataProvider) {
        this(exposureDataProvider, new InMemoryWarningTracker());
    }

    @Override
    public ExposureCheckResult checkExposureWarnings(TransactionType transactionType) {
        long previousExposure = exposureDataProvider.getPreAggregateExposure();
        long currentExposure = exposureDataProvider.getAggregateExposure();
        return checkExposureWarnings(previousExposure, currentExposure, transactionType);
    }

    @Override
    public ExposureCheckResult checkExposureWarnings(long previousExposure, long currentExposure,
                                                      TransactionType transactionType) {
        List<ExposureWarning> warnings = new ArrayList<>();
        List<String> suppressedWarningKeys = new ArrayList<>();

        // Check threshold crossing conditions
        checkThresholdWarnings(previousExposure, currentExposure, warnings, suppressedWarningKeys);

        // Check policy change conditions
        if (transactionType == TransactionType.POLICY_CHANGE) {
            checkPolicyChangeWarnings(previousExposure, currentExposure, warnings, suppressedWarningKeys);
        }

        return new ExposureCheckResult(warnings, suppressedWarningKeys);
    }

    /**
     * Checks all threshold crossing conditions
     */
    private void checkThresholdWarnings(long previousExposure, long currentExposure,
                                       List<ExposureWarning> warnings,
                                       List<String> suppressedWarningKeys) {
        // Check each threshold warning type
        checkThresholdCondition(WarningType.THRESHOLD_2_5M_TO_3M, previousExposure, currentExposure,
                warnings, suppressedWarningKeys);
        checkThresholdCondition(WarningType.THRESHOLD_3M_TO_3_5M, previousExposure, currentExposure,
                warnings, suppressedWarningKeys);
        checkThresholdCondition(WarningType.THRESHOLD_3_5M_TO_4M, previousExposure, currentExposure,
                warnings, suppressedWarningKeys);
        checkThresholdCondition(WarningType.THRESHOLD_4M_TO_5M, previousExposure, currentExposure,
                warnings, suppressedWarningKeys);
        checkThresholdCondition(WarningType.THRESHOLD_5M_TO_7_5M, previousExposure, currentExposure,
                warnings, suppressedWarningKeys);
        checkThresholdCondition(WarningType.THRESHOLD_7_5M_TO_10M, previousExposure, currentExposure,
                warnings, suppressedWarningKeys);
    }

    /**
     * Checks a specific threshold condition
     */
    private void checkThresholdCondition(WarningType warningType, long previousExposure, long currentExposure,
                                        List<ExposureWarning> warnings,
                                        List<String> suppressedWarningKeys) {
        // Check if previous exposure is in the range and current exposure exceeds the threshold
        if (previousExposure > warningType.getLowerBound() &&
            previousExposure <= warningType.getUpperBound() &&
            currentExposure > warningType.getThresholdOrDifference()) {

            String warningKey = generateWarningKey(warningType, previousExposure, currentExposure);

            if (warningTracker.hasWarningBeenRaised(warningKey)) {
                suppressedWarningKeys.add(warningKey);
            } else {
                ExposureWarning warning = createWarning(warningType, previousExposure, currentExposure, warningKey);
                warnings.add(warning);
                warningTracker.markWarningAsRaised(warningKey);
            }
        }
    }

    /**
     * Checks all policy change related warnings
     */
    private void checkPolicyChangeWarnings(long previousExposure, long currentExposure,
                                          List<ExposureWarning> warnings,
                                          List<String> suppressedWarningKeys) {
        long difference = Math.abs(currentExposure - previousExposure);

        checkPolicyChangeCondition(WarningType.POLICY_CHANGE_4M_TO_5M, previousExposure,
                currentExposure, difference, warnings, suppressedWarningKeys);
        checkPolicyChangeCondition(WarningType.POLICY_CHANGE_5M_TO_7_5M, previousExposure,
                currentExposure, difference, warnings, suppressedWarningKeys);
        checkPolicyChangeCondition(WarningType.POLICY_CHANGE_7_5M_TO_10M, previousExposure,
                currentExposure, difference, warnings, suppressedWarningKeys);
    }

    /**
     * Checks a specific policy change condition
     */
    private void checkPolicyChangeCondition(WarningType warningType, long previousExposure,
                                           long currentExposure, long difference,
                                           List<ExposureWarning> warnings,
                                           List<String> suppressedWarningKeys) {
        // Check if previous exposure is in the range and difference exceeds threshold
        if (previousExposure > warningType.getLowerBound() &&
            previousExposure <= warningType.getUpperBound() &&
            difference > warningType.getThresholdOrDifference()) {

            String warningKey = generateWarningKey(warningType, previousExposure, currentExposure);

            if (warningTracker.hasWarningBeenRaised(warningKey)) {
                suppressedWarningKeys.add(warningKey);
            } else {
                ExposureWarning warning = createWarning(warningType, previousExposure, currentExposure, warningKey);
                warnings.add(warning);
                warningTracker.markWarningAsRaised(warningKey);
            }
        }
    }

    /**
     * Generates a unique warning key
     */
    private String generateWarningKey(WarningType warningType, long previousExposure, long currentExposure) {
        // Generate a unique key based on warning type and exposure values
        return String.format("%s_PREV_%d_CURR_%d", warningType.getKey(), previousExposure, currentExposure);
    }

    /**
     * Creates an ExposureWarning object with appropriate message
     */
    private ExposureWarning createWarning(WarningType warningType, long previousExposure,
                                         long currentExposure, String warningKey) {
        String message = generateWarningMessage(warningType, previousExposure, currentExposure);

        return new ExposureWarning.Builder()
                .warningKey(warningKey)
                .warningType(warningType)
                .message(message)
                .previousExposure(previousExposure)
                .currentExposure(currentExposure)
                .difference(Math.abs(currentExposure - previousExposure))
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Generates a human-readable warning message
     */
    private String generateWarningMessage(WarningType warningType, long previousExposure, long currentExposure) {
        long difference = Math.abs(currentExposure - previousExposure);

        if (warningType.isPolicyChangeWarning()) {
            return String.format(
                "Policy change warning: Aggregate exposure increased by $%,d (from $%,d to $%,d). " +
                "Previous exposure was in range ($%,d - $%,d] and difference exceeds $%,d.",
                difference, previousExposure, currentExposure,
                warningType.getLowerBound(), warningType.getUpperBound(),
                warningType.getThresholdOrDifference()
            );
        } else {
            return String.format(
                "Threshold crossed: Aggregate exposure increased from $%,d to $%,d. " +
                "Previous exposure was in range ($%,d - $%,d] and current exposure exceeds $%,d threshold.",
                previousExposure, currentExposure,
                warningType.getLowerBound(), warningType.getUpperBound(),
                warningType.getThresholdOrDifference()
            );
        }
    }

    @Override
    public void clearWarning(String warningKey) {
        warningTracker.clearWarning(warningKey);
    }

    @Override
    public void clearAllWarnings() {
        warningTracker.clearAllWarnings();
    }

    @Override
    public WarningTracker getWarningTracker() {
        return warningTracker;
    }
}
