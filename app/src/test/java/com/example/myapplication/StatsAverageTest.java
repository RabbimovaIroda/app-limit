package com.example.myapplication;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class StatsAverageTest {

    @Test
    public void averageOverFullWeek() {
        assertEquals(30, StatsActivity.averageMinutes(new long[]{10, 20, 30, 40, 50, 30, 30}));
    }

    @Test
    public void emptyDaysBeforeHistoryStartAreSkipped() {
        // Telefon faqat oxirgi 2 kunni biladi: (40 + 20) / 2.
        assertEquals(30, StatsActivity.averageMinutes(new long[]{0, 0, 0, 0, 0, 40, 20}));
    }

    @Test
    public void emptyDayInTheMiddleStillCounts() {
        // O'rtadagi bo'sh kun haqiqiy "dam olish" kuni: (30 + 0 + 30) / 3.
        assertEquals(20, StatsActivity.averageMinutes(new long[]{0, 0, 0, 0, 30, 0, 30}));
    }

    @Test
    public void noDataGivesZero() {
        assertEquals(0, StatsActivity.averageMinutes(new long[7]));
    }
}
