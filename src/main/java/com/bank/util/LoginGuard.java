package com.bank.util;

import java.util.HashMap;
import java.util.Map;

/** Locks an account name for a while after too many wrong passwords. Time is passed in, so it is easy to test. */
public class LoginGuard {
    private static final class State { int failures; long lockedUntil; }

    private final int maxFailures;
    private final long lockMillis;
    private final Map<String, State> states = new HashMap<>();

    public LoginGuard(int maxFailures, long lockMillis) {
        this.maxFailures = maxFailures;
        this.lockMillis = lockMillis;
    }

    public synchronized boolean isLocked(String key, long now) {
        State s = states.get(key);
        if (s == null) return false;
        if (s.lockedUntil > now) return true;
        if (s.lockedUntil != 0) states.remove(key);   // lock expired, start fresh
        return false;
    }

    public synchronized long remainingMillis(String key, long now) {
        State s = states.get(key);
        return (s == null || s.lockedUntil <= now) ? 0 : s.lockedUntil - now;
    }

    public synchronized void recordFailure(String key, long now) {
        State s = states.computeIfAbsent(key, k -> new State());
        s.failures++;
        if (s.failures >= maxFailures) {
            s.lockedUntil = now + lockMillis;
            s.failures = 0;
        }
    }

    public synchronized void recordSuccess(String key) {
        states.remove(key);
    }
}
