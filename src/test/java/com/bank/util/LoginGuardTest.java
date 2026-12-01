package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class LoginGuardTest {
    private static final long LOCK = 5 * 60 * 1000L;

    @Test void locksAfterMaxFailures() {
        LoginGuard g = new LoginGuard(3, LOCK);
        g.recordFailure("a@x.com", 1000);
        g.recordFailure("a@x.com", 2000);
        assertFalse(g.isLocked("a@x.com", 2500));
        g.recordFailure("a@x.com", 3000);
        assertTrue(g.isLocked("a@x.com", 3500));
        assertEquals(LOCK - 500, g.remainingMillis("a@x.com", 3500));
    }
    @Test void lockExpiresAfterTheLockTime() {
        LoginGuard g = new LoginGuard(1, LOCK);
        g.recordFailure("a@x.com", 0);
        assertTrue(g.isLocked("a@x.com", LOCK - 1));
        assertFalse(g.isLocked("a@x.com", LOCK + 1));
    }
    @Test void successClearsTheFailures() {
        LoginGuard g = new LoginGuard(2, LOCK);
        g.recordFailure("a@x.com", 0);
        g.recordSuccess("a@x.com");
        g.recordFailure("a@x.com", 10);
        assertFalse(g.isLocked("a@x.com", 20));
    }
    @Test void otherUsersAreNotAffected() {
        LoginGuard g = new LoginGuard(1, LOCK);
        g.recordFailure("a@x.com", 0);
        assertFalse(g.isLocked("b@x.com", 1));
    }
}
