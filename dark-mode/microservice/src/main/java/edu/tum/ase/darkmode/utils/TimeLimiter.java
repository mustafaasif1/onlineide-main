package edu.tum.ase.darkmode.utils;

import java.util.Timer;
import java.util.TimerTask;

/**
 * This functions as a request limiter, that locks itself when calling {@link #limit()} and waits
 * for {@link #durationMs} before unlocking again.
 *
 * Callers can check the lock status via {@link #onCooldown()}.
 */
public final class TimeLimiter {
    private final Timer timer = new Timer();
    private final long durationMs;

    private boolean cooldown = false;

    public TimeLimiter(final long durationMs) {
        this.durationMs = durationMs;
    }

    /**
     * Starts a timer that releaes {@link #cooldown} after {@link #durationMs} milli-seconds.
     */
    public void limit() {
        if(this.cooldown) {
            // Already limiting -> Just return
            return;
        }

        // Set on cooldown
        this.cooldown = true;
        // Run timer which will wait for the specified time until it releases
        this.timer.schedule(new ReleaseTask(), this.durationMs);
    }

    /**
     * @return true when requests should be limited, false otherwise.
     */
    public boolean onCooldown() {
        return this.cooldown;
    }

    /**
     * Nested {@link TimerTask} who is solely responsible for releasing {@link #cooldown}.
     */
    private class ReleaseTask extends TimerTask {
        @Override
        public void run() {
            TimeLimiter.this.cooldown = false;
        }
    }
}
