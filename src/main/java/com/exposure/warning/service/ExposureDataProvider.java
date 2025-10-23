package com.exposure.warning.service;

/**
 * Interface for providing aggregate exposure data
 * Implementations should provide the actual logic for retrieving exposure values
 */
public interface ExposureDataProvider {

    /**
     * Gets the current aggregate exposure amount
     *
     * @return current aggregate exposure in dollars
     */
    long getAggregateExposure();

    /**
     * Gets the previous aggregate exposure amount
     *
     * @return previous aggregate exposure in dollars
     */
    long getPreAggregateExposure();
}
