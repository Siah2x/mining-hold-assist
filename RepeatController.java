package org.accessibility.miningholdassist;

final class RepeatController {
    private final long intervalNanos;
    private long nextClickAtNanos;
    private boolean wasHeld;

    RepeatController(long intervalNanos) {
        this.intervalNanos = Math.max(1L, intervalNanos);
    }

    boolean tick(boolean active, boolean held, long nowNanos) {
        if (!active || !held) {
            reset();
            return false;
        }

        if (!wasHeld) {
            wasHeld = true;
            nextClickAtNanos = nowNanos + intervalNanos;
            return false;
        }

        if (nowNanos < nextClickAtNanos) {
            return false;
        }

        nextClickAtNanos = nowNanos + intervalNanos;
        return true;
    }

    void reset() {
        wasHeld = false;
        nextClickAtNanos = 0L;
    }
}
