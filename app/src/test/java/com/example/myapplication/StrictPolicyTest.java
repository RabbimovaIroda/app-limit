package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StrictPolicyTest {

    private static final long NOW = 1_000_000_000L;

    @Test
    public void wait_pendingThenOpenThenExpired() {
        long readyAt = NOW + StrictPolicy.WAIT;
        assertEquals(StrictPolicy.WaitState.NONE, StrictPolicy.waitState(0, NOW));
        assertEquals(StrictPolicy.WaitState.PENDING, StrictPolicy.waitState(readyAt, NOW));
        assertEquals(StrictPolicy.WaitState.PENDING, StrictPolicy.waitState(readyAt, readyAt - 1));
        assertEquals(StrictPolicy.WaitState.OPEN, StrictPolicy.waitState(readyAt, readyAt));
        assertEquals(StrictPolicy.WaitState.OPEN,
                StrictPolicy.waitState(readyAt, readyAt + StrictPolicy.OPEN_WINDOW - 1));
        assertEquals(StrictPolicy.WaitState.NONE,
                StrictPolicy.waitState(readyAt, readyAt + StrictPolicy.OPEN_WINDOW));
    }

    @Test
    public void pin_fourToSixDigits() {
        assertTrue(StrictPolicy.isValidPin("1234"));
        assertTrue(StrictPolicy.isValidPin("123456"));
        assertFalse(StrictPolicy.isValidPin("123"));
        assertFalse(StrictPolicy.isValidPin("1234567"));
        assertFalse(StrictPolicy.isValidPin("12a4"));
        assertFalse(StrictPolicy.isValidPin(null));
    }

    @Test
    public void hash_dependsOnPinAndSalt() {
        String h = StrictPolicy.hash("1234", "salt");
        assertEquals(h, StrictPolicy.hash("1234", "salt"));
        assertNotEquals(h, StrictPolicy.hash("1235", "salt"));
        assertNotEquals(h, StrictPolicy.hash("1234", "other"));
        assertEquals(64, h.length());
    }

    @Test
    public void lockout_afterFiveFailures() {
        assertEquals(0, StrictPolicy.lockoutAfterFailure(4, NOW));
        assertEquals(NOW + StrictPolicy.LOCKOUT, StrictPolicy.lockoutAfterFailure(5, NOW));
    }
}
