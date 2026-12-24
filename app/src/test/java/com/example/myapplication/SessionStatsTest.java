package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class SessionStatsTest {

    private static final long MIN = TimeUnit.MINUTES.toMillis(1);
    private static final long DAY = TimeUnit.DAYS.toMillis(1);
    private static final long D0 = 100 * DAY; // "bugun" boshlanishi

    @Test
    public void parse_oldAndNewFormats() {
        SessionStats.Entry old = SessionStats.parse("1000:61000");
        assertEquals(60000, old.focus);
        assertFalse(old.pomodoro);
        SessionStats.Entry pomo = SessionStats.parse("0:3300000:3000000:p");
        assertTrue(pomo.pomodoro);
        assertEquals(3000000, pomo.focus);
        assertNull(SessionStats.parse("abc"));
        assertNull(SessionStats.parse(""));
        assertEquals("0:3300000:3000000:p", pomo.format());
    }

    @Test
    public void day_countsQuickAndPomodoro() {
        List<SessionStats.Entry> entries = SessionStats.parseAll(
                (D0 + 60 * MIN) + ":" + (D0 + 90 * MIN) + ","          // 30 daq tezkor
                        + (D0 + 120 * MIN) + ":" + (D0 + 175 * MIN) + ":" + (50 * MIN) + ":p," // pomodoro, 50 daq fokus
                        + (D0 - DAY) + ":" + (D0 - DAY + 10 * MIN));     // kecha
        SessionStats.Day today = SessionStats.forDay(entries, D0, D0 + DAY);
        assertEquals(2, today.sessions);
        assertEquals(30 * MIN, today.quickMillis);
        assertEquals(50 * MIN, today.pomodoroMillis);
        assertEquals(80 * MIN, today.focusMillis());
        assertEquals(50 * MIN, today.longestMillis);
        assertEquals(1, SessionStats.forDay(entries, D0 - DAY, D0).sessions);
    }

    @Test
    public void quickSessionOverMidnight_isSplit() {
        List<SessionStats.Entry> entries = SessionStats.parseAll(
                (D0 - 30 * MIN) + ":" + (D0 + 45 * MIN));
        assertEquals(30 * MIN, SessionStats.forDay(entries, D0 - DAY, D0).quickMillis);
        assertEquals(45 * MIN, SessionStats.forDay(entries, D0, D0 + DAY).quickMillis);
    }

    @Test
    public void emptyHistory() {
        SessionStats.Day day = SessionStats.forDay(SessionStats.parseAll(""), D0, D0 + DAY);
        assertEquals(0, day.sessions);
        assertEquals(0, day.focusMillis());
    }
}
