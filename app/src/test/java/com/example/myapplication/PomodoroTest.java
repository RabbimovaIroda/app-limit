package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class PomodoroTest {

    private static final long MIN = TimeUnit.MINUTES.toMillis(1);
    private static final long START = 1_000_000_000L;

    /** 25 daqiqa fokus, 5 daqiqa tanaffus, 4 tsikl. */
    private static Pomodoro classic() {
        return new Pomodoro(START, 25 * MIN, 5 * MIN, 4, Collections.singleton("yt"));
    }

    @Test
    public void totalLength_hasNoBreakAfterLastFocus() {
        assertEquals(START + 115 * MIN, classic().end());
        assertEquals(115, PomodoroSheet.totalMinutes(25, 5, 4));
        assertEquals(25, PomodoroSheet.totalMinutes(25, 5, 1));
    }

    @Test
    public void phases_followFocusBreakOrder() {
        Pomodoro p = classic();
        assertEquals(0, p.phaseIndex(START));
        assertEquals(0, p.phaseIndex(START + 25 * MIN - 1));
        assertEquals(1, p.phaseIndex(START + 25 * MIN));
        assertEquals(2, p.phaseIndex(START + 30 * MIN));
        assertEquals(6, p.phaseIndex(START + 114 * MIN));
        assertEquals(-1, p.phaseIndex(START + 115 * MIN));
        assertEquals(-1, p.phaseIndex(START - 1));
        assertEquals(Pomodoro.Phase.BREAK, Pomodoro.phaseOf(3));
        assertEquals(2, Pomodoro.cycleOf(3));
        assertTrue(p.isLastFocus(6));
        assertFalse(p.isLastFocus(4));
    }

    @Test
    public void phaseEnds() {
        Pomodoro p = classic();
        assertEquals(START + 25 * MIN, p.phaseEnd(0));
        assertEquals(START + 30 * MIN, p.phaseEnd(1));
        assertEquals(START + 55 * MIN, p.phaseEnd(2));
        assertEquals(p.end(), p.phaseEnd(6));
    }

    @Test
    public void blocksOnlyDuringFocus() {
        Pomodoro p = classic();
        assertTrue(p.blocks("yt", START + MIN));
        assertFalse(p.blocks("yt", START + 27 * MIN));
        assertFalse(p.blocks("chrome", START + MIN));
        assertFalse(p.blocks("yt", p.end()));
    }

    @Test
    public void focusDone_countsOnlyFocusTime() {
        Pomodoro p = classic();
        assertEquals(10 * MIN, p.focusDone(START + 10 * MIN));
        assertEquals(25 * MIN, p.focusDone(START + 28 * MIN));
        assertEquals(35 * MIN, p.focusDone(START + 40 * MIN));
        assertEquals(100 * MIN, p.focusDone(p.end() + 60 * MIN));
    }
}
