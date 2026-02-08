package com.bopersonal;

/**
 * Manages chess game timers for competitive play.
 * Each player has a separate timer countdown.
 */
public class GameTimer {
    private long whiteTimeMs;
    private long blackTimeMs;
    private long whiteStartTimeMs;
    private long blackStartTimeMs;
    private String currentPlayer;
    private long lastSwitchTime;
    private volatile boolean isRunning;
    private boolean isWhiteActive;

    public GameTimer(long initialTimeMs) {
        this.whiteTimeMs = initialTimeMs;
        this.blackTimeMs = initialTimeMs;
        this.whiteStartTimeMs = initialTimeMs;
        this.blackStartTimeMs = initialTimeMs;
        this.lastSwitchTime = System.currentTimeMillis();
        this.isRunning = false;
        this.isWhiteActive = true;
    }

    public void start() {
        this.isRunning = true;
        this.lastSwitchTime = System.currentTimeMillis();
    }

    public void pause() {
        if (isRunning) {
            updateCurrentPlayerTime();
            this.isRunning = false;
        }
    }

    public void resume() {
        if (!isRunning) {
            this.isRunning = true;
            this.lastSwitchTime = System.currentTimeMillis();
        }
    }

    public void switchPlayer(boolean toWhite) {
        if (isRunning) {
            updateCurrentPlayerTime();
        }
        this.isWhiteActive = toWhite;
        this.lastSwitchTime = System.currentTimeMillis();
    }

    private void updateCurrentPlayerTime() {
        long elapsedMs = System.currentTimeMillis() - lastSwitchTime;
        if (isWhiteActive) {
            whiteTimeMs -= elapsedMs;
            if (whiteTimeMs < 0) whiteTimeMs = 0;
        } else {
            blackTimeMs -= elapsedMs;
            if (blackTimeMs < 0) blackTimeMs = 0;
        }
    }

    public long getWhiteTimeMs() {
        if (isRunning && isWhiteActive) {
            long elapsedMs = System.currentTimeMillis() - lastSwitchTime;
            return Math.max(0, whiteTimeMs - elapsedMs);
        }
        return whiteTimeMs;
    }

    public long getBlackTimeMs() {
        if (isRunning && !isWhiteActive) {
            long elapsedMs = System.currentTimeMillis() - lastSwitchTime;
            return Math.max(0, blackTimeMs - elapsedMs);
        }
        return blackTimeMs;
    }

    public boolean isWhiteOutOfTime() {
        return getWhiteTimeMs() <= 0;
    }

    public boolean isBlackOutOfTime() {
        return getBlackTimeMs() <= 0;
    }

    public String getFormattedWhiteTime() {
        return formatTime(getWhiteTimeMs());
    }

    public String getFormattedBlackTime() {
        return formatTime(getBlackTimeMs());
    }

    private String formatTime(long timeMs) {
        long seconds = timeMs / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        seconds = seconds % 60;
        minutes = minutes % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%d:%02d", minutes, seconds);
        }
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void stop() {
        this.isRunning = false;
    }
}
