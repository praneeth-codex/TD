package com.exposure.warning.model;

import com.exposure.warning.enums.WarningType;

import java.time.LocalDateTime;

/**
 * Represents an exposure warning that has been triggered
 */
public class ExposureWarning {
    private final String warningKey;
    private final WarningType warningType;
    private final String message;
    private final long previousExposure;
    private final long currentExposure;
    private final long difference;
    private final LocalDateTime timestamp;

    private ExposureWarning(Builder builder) {
        this.warningKey = builder.warningKey;
        this.warningType = builder.warningType;
        this.message = builder.message;
        this.previousExposure = builder.previousExposure;
        this.currentExposure = builder.currentExposure;
        this.difference = builder.difference;
        this.timestamp = builder.timestamp;
    }

    public String getWarningKey() {
        return warningKey;
    }

    public WarningType getWarningType() {
        return warningType;
    }

    public String getMessage() {
        return message;
    }

    public long getPreviousExposure() {
        return previousExposure;
    }

    public long getCurrentExposure() {
        return currentExposure;
    }

    public long getDifference() {
        return difference;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "ExposureWarning{" +
                "warningKey='" + warningKey + '\'' +
                ", warningType=" + warningType +
                ", message='" + message + '\'' +
                ", previousExposure=" + previousExposure +
                ", currentExposure=" + currentExposure +
                ", difference=" + difference +
                ", timestamp=" + timestamp +
                '}';
    }

    public static class Builder {
        private String warningKey;
        private WarningType warningType;
        private String message;
        private long previousExposure;
        private long currentExposure;
        private long difference;
        private LocalDateTime timestamp;

        public Builder warningKey(String warningKey) {
            this.warningKey = warningKey;
            return this;
        }

        public Builder warningType(WarningType warningType) {
            this.warningType = warningType;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder previousExposure(long previousExposure) {
            this.previousExposure = previousExposure;
            return this;
        }

        public Builder currentExposure(long currentExposure) {
            this.currentExposure = currentExposure;
            return this;
        }

        public Builder difference(long difference) {
            this.difference = difference;
            return this;
        }

        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public ExposureWarning build() {
            if (timestamp == null) {
                timestamp = LocalDateTime.now();
            }
            return new ExposureWarning(this);
        }
    }
}
