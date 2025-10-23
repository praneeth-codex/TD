package com.exposure.warning.service;

import com.exposure.warning.enums.TransactionType;
import com.exposure.warning.model.ExposureCheckResult;
import com.exposure.warning.model.ExposureWarning;

/**
 * Service for checking aggregate exposure thresholds and generating warnings
 */
public interface AggregateExposureWarningService {

    /**
     * Checks aggregate exposure thresholds and generates warnings if conditions are met
     *
     * @param transactionType the type of transaction being processed
     * @return result containing any warnings that were triggered
     */
    ExposureCheckResult checkExposureWarnings(TransactionType transactionType);

    /**
     * Checks aggregate exposure thresholds with custom exposure values
     *
     * @param previousExposure the previous aggregate exposure
     * @param currentExposure the current aggregate exposure
     * @param transactionType the type of transaction being processed
     * @return result containing any warnings that were triggered
     */
    ExposureCheckResult checkExposureWarnings(long previousExposure, long currentExposure,
                                              TransactionType transactionType);

    /**
     * Clears a specific warning, allowing it to be raised again
     *
     * @param warningKey the unique key identifying the warning to clear
     */
    void clearWarning(String warningKey);

    /**
     * Clears all tracked warnings
     */
    void clearAllWarnings();

    /**
     * Gets the current warning tracker instance
     *
     * @return the warning tracker
     */
    WarningTracker getWarningTracker();
}
