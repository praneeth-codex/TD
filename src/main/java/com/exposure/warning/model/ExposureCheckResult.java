package com.exposure.warning.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result of an exposure check operation
 */
public class ExposureCheckResult {
    private final List<ExposureWarning> warnings;
    private final List<String> suppressedWarningKeys;

    public ExposureCheckResult(List<ExposureWarning> warnings, List<String> suppressedWarningKeys) {
        this.warnings = warnings != null ? new ArrayList<>(warnings) : new ArrayList<>();
        this.suppressedWarningKeys = suppressedWarningKeys != null ?
            new ArrayList<>(suppressedWarningKeys) : new ArrayList<>();
    }

    public List<ExposureWarning> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }

    public List<String> getSuppressedWarningKeys() {
        return Collections.unmodifiableList(suppressedWarningKeys);
    }

    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    public int getWarningCount() {
        return warnings.size();
    }

    public int getSuppressedCount() {
        return suppressedWarningKeys.size();
    }

    @Override
    public String toString() {
        return "ExposureCheckResult{" +
                "warningCount=" + warnings.size() +
                ", suppressedCount=" + suppressedWarningKeys.size() +
                '}';
    }
}
