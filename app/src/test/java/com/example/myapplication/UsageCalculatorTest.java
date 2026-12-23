package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class UsageCalculatorTest {

    private static final long DAY_START = 1000;
    private final UsageCalculator calculator = new UsageCalculator(DAY_START);

    private void assertTotal(long expected, String app, long now) {
        assertEquals(Long.valueOf(expected), calculator.finish(now).totals.get(app));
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
        assertNull(calculator.finish(2000).totals.get("a"));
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
    public void reportsOnlyAppsThatAreStillOpen() {
        calculator.onOpened("a", "Main", 1100);
        calculator.onClosed("a", "Main", 1200);
        calculator.onOpened("b", "Main", 1200);
        assertEquals(Collections.singleton("b"), calculator.finish(2000).openApps);
    }

    @Test
    public void sessionOverMidnightIsSplitBetweenDays() {
        UsageCalculator twoDays = new UsageCalculator(1000, 2000);
        twoDays.onOpened("a", "Main", 1900);
        twoDays.onClosed("a", "Main", 2100);
        List<Map<String, Long>> days = twoDays.finishDays(3000);
        assertEquals(Long.valueOf(100), days.get(0).get("a"));
        assertEquals(Long.valueOf(100), days.get(1).get("a"));
    }

    @Test
    public void eachDayKeepsItsOwnTotals() {
        UsageCalculator threeDays = new UsageCalculator(1000, 2000, 3000);
        threeDays.onOpened("a", "Main", 1100);
        threeDays.onClosed("a", "Main", 1300);
        threeDays.onOpened("b", "Main", 3100);
        List<Map<String, Long>> days = threeDays.finishDays(3500);
        assertEquals(Long.valueOf(200), days.get(0).get("a"));
        assertTrue(days.get(1).isEmpty());
        assertEquals(Long.valueOf(400), days.get(2).get("b"));
    }

    @Test
    public void todayResultUsesLastDay() {
        UsageCalculator twoDays = new UsageCalculator(1000, 2000);
        twoDays.onOpened("a", "Main", 1500);
        twoDays.onClosed("a", "Main", 2500);
        assertEquals(Long.valueOf(500), twoDays.finish(3000).totals.get("a"));
    }

    @Test
    public void screenOffStopsCounting() {
        calculator.onOpened("a", "Main", 1100);
        calculator.onAllClosed(1300);
        assertTotal(200, "a", 2000);
    }
}
