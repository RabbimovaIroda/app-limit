package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class UsageCalculatorTest {

    private static final long DAY_START = 1000;
    private final UsageCalculator calculator = new UsageCalculator(DAY_START);

    private void assertTotal(long expected, String app, long now) {
        assertEquals(Long.valueOf(expected), calculator.finish(now).get(app));
    }

    @Test
    public void addsSeveralSessions() {
        calculator.onOpened("a", "Main", 1100);
        calculator.onClosed("a", "Main", 1200);
        calculator.onOpened("a", "Main", 1500);
        calculator.onClosed("a", "Main", 1550);
        assertTotal(150, "a", 2000);
    }

    @Test
    public void countsOnlyTimeAfterMidnight() {
        calculator.onOpened("a", "Main", 400);
        calculator.onClosed("a", "Main", 1300);
        assertTotal(300, "a", 2000);
    }

    @Test
    public void ignoresYesterday() {
        calculator.onOpened("a", "Main", 400);
        calculator.onClosed("a", "Main", 900);
        assertNull(calculator.finish(2000).get("a"));
    }

    @Test
    public void countsAppThatIsStillOpen() {
        calculator.onOpened("a", "Main", 1600);
        assertTotal(400, "a", 2000);
    }

    @Test
    public void overlappingScreensAreNotCountedTwice() {
        calculator.onOpened("a", "Main", 1100);
        calculator.onOpened("a", "Details", 1200);
        calculator.onClosed("a", "Main", 1250);
        calculator.onClosed("a", "Details", 1400);
        assertTotal(300, "a", 2000);
    }

    @Test
    public void pauseThenStopIsCountedOnce() {
        calculator.onOpened("a", "Main", 1100);
        calculator.onClosed("a", "Main", 1200);
        calculator.onClosed("a", "Main", 1700);
        assertTotal(100, "a", 2000);
    }

    @Test
    public void screenOffStopsCounting() {
        calculator.onOpened("a", "Main", 1100);
        calculator.onAllClosed(1300);
        assertTotal(200, "a", 2000);
    }
}
