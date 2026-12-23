package com.example.myapplication;

import static com.example.myapplication.LimitStore.NO_LIMIT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;

public class LimitRulesTest {

    @Test
    public void firstLimitAppliesNow() {
        assertTrue(LimitRules.appliesNow(NO_LIMIT, 60));
    }

    @Test
    public void smallerLimitAppliesNow() {
        assertTrue(LimitRules.appliesNow(60, 30));
    }

    @Test
    public void sameLimitAppliesNow() {
        assertTrue(LimitRules.appliesNow(60, 60));
    }

    @Test
    public void biggerLimitWaitsForTomorrow() {
        assertFalse(LimitRules.appliesNow(30, 120));
    }

    @Test
    public void removingLimitWaitsForTomorrow() {
        assertFalse(LimitRules.appliesNow(30, NO_LIMIT));
    }

    @Test
    public void dayKeyCrossesYearEnd() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2026, Calendar.DECEMBER, 31);
        assertEquals(20261231, LimitRules.dayKey(calendar));
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        assertEquals(20270101, LimitRules.dayKey(calendar));
    }

    @Test
    public void minutesUntilMidnightInEvening() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2026, Calendar.DECEMBER, 23, 18, 40, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        assertEquals(5 * 60 + 20, LimitRules.minutesUntilMidnight(calendar));
    }

    @Test
    public void lastSecondsRoundUpToOneMinute() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2026, Calendar.DECEMBER, 31, 23, 59, 30);
        calendar.set(Calendar.MILLISECOND, 0);
        assertEquals(1, LimitRules.minutesUntilMidnight(calendar));
    }
}
