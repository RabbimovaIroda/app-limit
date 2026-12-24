package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class StatsMathTest {

    @Test
    public void averageOverFullWeek() {
        assertEquals(30, StatsMath.averageMinutes(new long[]{10, 20, 30, 40, 50, 30, 30}));
    }

    @Test
    public void emptyDaysBeforeHistoryStartAreSkipped() {
        // Telefon faqat oxirgi 2 kunni biladi: (40 + 20) / 2.
        assertEquals(30, StatsMath.averageMinutes(new long[]{0, 0, 0, 0, 0, 40, 20}));
    }

    @Test
    public void emptyDayInTheMiddleStillCounts() {
        // O'rtadagi bo'sh kun haqiqiy "dam olish" kuni: (30 + 0 + 30) / 3.
        assertEquals(20, StatsMath.averageMinutes(new long[]{0, 0, 0, 0, 30, 0, 30}));
    }

    @Test
    public void noDataGivesZero() {
        assertEquals(0, StatsMath.averageMinutes(new long[7]));
    }

    @Test
    public void splitMinutesKeepsTheTotal() {
        // Uchta bo'lak 40 soniyadan: jami 2 daqiqa, alohida esa 0 dan.
        long[] parts = StatsMath.splitMinutes(new long[]{40_000, 40_000, 40_000});
        assertEquals(2, parts[0] + parts[1] + parts[2]);
    }

    @Test
    public void splitMinutesGivesRemainderToLargestRest() {
        // 1:50 va 0:20 -> jami 2:10 = 2 daqiqa. Qolgan 1 daqiqa 50 soniyalik qoldiqqa.
        long[] parts = StatsMath.splitMinutes(new long[]{110_000, 20_000});
        assertEquals(2, parts[0]);
        assertEquals(0, parts[1]);
    }

    @Test
    public void percentChange() {
        assertEquals(Integer.valueOf(-25), StatsMath.percentChange(120, 90));
        assertEquals(Integer.valueOf(50), StatsMath.percentChange(60, 90));
        assertEquals(Integer.valueOf(0), StatsMath.percentChange(60, 60));
        assertNull(StatsMath.percentChange(0, 90)); // O'tgan hafta ma'lumoti yo'q
    }
}
