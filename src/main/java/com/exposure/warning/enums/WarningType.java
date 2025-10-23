package com.exposure.warning.enums;

/**
 * Enum representing different types of exposure warnings
 */
public enum WarningType {
    THRESHOLD_2_5M_TO_3M("THRESHOLD_2_5M_TO_3M", 2_499_999, 2_999_999, 2_999_999),
    THRESHOLD_3M_TO_3_5M("THRESHOLD_3M_TO_3_5M", 2_999_999, 3_499_999, 3_499_999),
    THRESHOLD_3_5M_TO_4M("THRESHOLD_3_5M_TO_4M", 3_499_999, 3_999_999, 3_999_999),
    THRESHOLD_4M_TO_5M("THRESHOLD_4M_TO_5M", 3_999_999, 4_999_999, 4_999_999),
    THRESHOLD_5M_TO_7_5M("THRESHOLD_5M_TO_7_5M", 4_999_999, 7_499_999, 7_499_999),
    THRESHOLD_7_5M_TO_10M("THRESHOLD_7_5M_TO_10M", 7_499_999, 9_999_999, 9_999_999),

    POLICY_CHANGE_4M_TO_5M("POLICY_CHANGE_4M_TO_5M", 3_999_999, 4_999_999, 500_000),
    POLICY_CHANGE_5M_TO_7_5M("POLICY_CHANGE_5M_TO_7_5M", 4_999_999, 7_499_999, 500_000),
    POLICY_CHANGE_7_5M_TO_10M("POLICY_CHANGE_7_5M_TO_10M", 7_499_999, 9_999_999, 500_000);

    private final String key;
    private final long lowerBound;
    private final long upperBound;
    private final long thresholdOrDifference;

    WarningType(String key, long lowerBound, long upperBound, long thresholdOrDifference) {
        this.key = key;
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.thresholdOrDifference = thresholdOrDifference;
    }

    public String getKey() {
        return key;
    }

    public long getLowerBound() {
        return lowerBound;
    }

    public long getUpperBound() {
        return upperBound;
    }

    public long getThresholdOrDifference() {
        return thresholdOrDifference;
    }

    public boolean isPolicyChangeWarning() {
        return this == POLICY_CHANGE_4M_TO_5M ||
               this == POLICY_CHANGE_5M_TO_7_5M ||
               this == POLICY_CHANGE_7_5M_TO_10M;
    }
}
