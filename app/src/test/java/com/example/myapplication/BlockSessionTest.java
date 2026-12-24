package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class BlockSessionTest {

    private static final long MINUTE = TimeUnit.MINUTES.toMillis(1);
    private static final String YOUTUBE = "com.google.android.youtube";

    private static BlockSession timer(long start, long minutes) {
        return new BlockSession(start, start + minutes * MINUTE, Collections.singleton(YOUTUBE));
    }

    @Test
    public void timerBlocksUntilItEnds() {
        BlockSession session = timer(0, 30);
        assertTrue(session.blocks(YOUTUBE, 29 * MINUTE));
        assertFalse(session.blocks(YOUTUBE, 30 * MINUTE)); // Aynan tugagan payt - ochiq
        assertFalse(session.isActive(31 * MINUTE));
    }

    @Test
    public void onlySelectedAppsAreBlocked() {
        assertFalse(timer(0, 30).blocks("com.android.chrome", MINUTE));
    }

    @Test
    public void sessionWithoutTimerNeverEndsByItself() {
        BlockSession session = new BlockSession(0, BlockSession.UNTIL_STOPPED,
                Collections.singleton(YOUTUBE));
        assertTrue(session.blocks(YOUTUBE, TimeUnit.DAYS.toMillis(10)));
        assertEquals(-1, session.remainingMillis(MINUTE));
    }

    @Test
    public void remainingTimeAndFraction() {
        BlockSession session = timer(0, 60);
        assertEquals(45 * MINUTE, session.remainingMillis(15 * MINUTE));
        assertEquals(0.75f, session.remainingFraction(15 * MINUTE), 0.001f);
        assertEquals(0, session.remainingMillis(90 * MINUTE)); // Manfiy bo'lmaydi
    }

    @Test
    public void shortTimeRoundsUp() {
        assertEquals(1, ShortTime.minutesRoundedUp(30_000));   // 30 soniya -> 1 d
        assertEquals(130, ShortTime.minutesRoundedUp(130 * MINUTE));
        assertEquals(0, ShortTime.minutesRoundedUp(0));
    }
}
