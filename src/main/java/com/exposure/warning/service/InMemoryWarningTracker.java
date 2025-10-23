package com.exposure.warning.service;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of WarningTracker using ConcurrentHashMap for thread safety
 */
public class InMemoryWarningTracker implements WarningTracker {

    private final Set<String> raisedWarnings = ConcurrentHashMap.newKeySet();

    @Override
    public boolean hasWarningBeenRaised(String warningKey) {
        return raisedWarnings.contains(warningKey);
    }

    @Override
    public void markWarningAsRaised(String warningKey) {
        raisedWarnings.add(warningKey);
    }

    @Override
    public void clearWarning(String warningKey) {
        raisedWarnings.remove(warningKey);
    }

    @Override
    public void clearAllWarnings() {
        raisedWarnings.clear();
    }

    @Override
    public Set<String> getRaisedWarnings() {
        return Collections.unmodifiableSet(raisedWarnings);
    }
}
