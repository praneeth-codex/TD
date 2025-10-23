package com.exposure.warning.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which warnings have already been raised to prevent duplicate warnings
 */
public interface WarningTracker {

    /**
     * Checks if a warning with the given key has already been raised
     *
     * @param warningKey the unique key identifying the warning
     * @return true if the warning has already been raised, false otherwise
     */
    boolean hasWarningBeenRaised(String warningKey);

    /**
     * Marks a warning as raised
     *
     * @param warningKey the unique key identifying the warning
     */
    void markWarningAsRaised(String warningKey);

    /**
     * Clears a specific warning, allowing it to be raised again
     *
     * @param warningKey the unique key identifying the warning
     */
    void clearWarning(String warningKey);

    /**
     * Clears all tracked warnings
     */
    void clearAllWarnings();

    /**
     * Gets all warning keys that have been raised
     *
     * @return set of warning keys
     */
    Set<String> getRaisedWarnings();
}
