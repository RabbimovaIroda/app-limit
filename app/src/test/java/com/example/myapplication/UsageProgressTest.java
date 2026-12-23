package com.example.myapplication;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class UsageProgressTest {

    @Test
    public void percentRoundsDown() {
        assertEquals(30, UsageProgress.percent(9, 30));
        assertEquals(33, UsageProgress.percent(10, 30));
    }

    @Test
    public void percentCanGoOverHundred() {
        assertEquals(150, UsageProgress.percent(45, 30));
    }

    @Test
    public void noLimitGivesZero() {
        assertEquals(0, UsageProgress.percent(45, 0));
    }

    @Test
    public void levelBoundaries() {
        assertEquals(UsageProgress.Level.LOW, UsageProgress.level(0));
        assertEquals(UsageProgress.Level.LOW, UsageProgress.level(59));
        assertEquals(UsageProgress.Level.MEDIUM, UsageProgress.level(60));
        assertEquals(UsageProgress.Level.MEDIUM, UsageProgress.level(84));
        assertEquals(UsageProgress.Level.HIGH, UsageProgress.level(85));
        assertEquals(UsageProgress.Level.HIGH, UsageProgress.level(150));
    }

    @Test
    public void minutesInputIsValidated() {
        assertEquals(45, LimitSheet.parseMinutes(" 45 "));
        assertEquals(1440, LimitSheet.parseMinutes("1440"));
        assertEquals(-1, LimitSheet.parseMinutes("0"));
        assertEquals(-1, LimitSheet.parseMinutes("1441"));
        assertEquals(-1, LimitSheet.parseMinutes(""));
        assertEquals(-1, LimitSheet.parseMinutes("abc"));
    }
}
