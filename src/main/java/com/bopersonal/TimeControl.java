package com.bopersonal;

/**
 * Standard chess time controls for competitive play.
 */
public enum TimeControl {
    // Format: Rapid, Blitz, Bullet, and other competitive time formats
    BULLET_1("1 minute", 1 * 60 * 1000),
    BULLET_3("3 minutes", 3 * 60 * 1000),
    BLITZ_5("5 minutes", 5 * 60 * 1000),
    BLITZ_10("10 minutes", 10 * 60 * 1000),
    RAPID_15("15 minutes", 15 * 60 * 1000),
    RAPID_25("25 minutes", 25 * 60 * 1000),
    CLASSICAL_30("30 minutes", 30 * 60 * 1000),
    CLASSICAL_60("60 minutes", 60 * 60 * 1000),
    CLASSICAL_180("3 hours", 3 * 60 * 60 * 1000),
    UNLIMITED("Unlimited", Long.MAX_VALUE);

    private String displayName;
    private long timeMs;

    TimeControl(String displayName, long timeMs) {
        this.displayName = displayName;
        this.timeMs = timeMs;
    }

    public String getDisplayName() {
        return displayName;
    }

    public long getTimeMs() {
        return timeMs;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
