package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

public class BlockRuleTest {

    private static final String APP = "com.instagram.android";

    /** 2026-12-21 dushanba. {@code day}: 0 = dushanba, 4 = juma, 5 = shanba. */
    private static Calendar time(int day, int hour, int minute) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tashkent"));
        c.clear();
        c.set(2026, Calendar.DECEMBER, 21 + day, hour, minute);
        return c;
    }

    private static BlockRule schedule(int start, int end, int days) {
        BlockRule rule = new BlockRule();
        rule.id = "work";
        rule.apps.add(APP);
        rule.startMinute = start;
        rule.endMinute = end;
        rule.days = days;
        return rule;
    }

    @Test
    public void daytimeScheduleOnWeekdays() {
        BlockRule work = schedule(9 * 60, 17 * 60, BlockRule.WEEKDAYS);
        assertTrue(work.scheduleBlocks(APP, time(0, 9, 0)));    // Dushanba 09:00 - boshlandi
        assertTrue(work.scheduleBlocks(APP, time(0, 16, 59)));
        assertFalse(work.scheduleBlocks(APP, time(0, 17, 0)));  // 17:00 - tugadi
        assertFalse(work.scheduleBlocks(APP, time(0, 8, 59)));
        assertFalse(work.scheduleBlocks(APP, time(5, 12, 0)));  // Shanba - yo'q
        assertFalse(work.scheduleBlocks("other.app", time(0, 12, 0)));
    }

    @Test
    public void activeUntilEnd() {
        BlockRule work = schedule(9 * 60, 17 * 60, BlockRule.WEEKDAYS);
        assertEquals(time(0, 17, 0).getTimeInMillis(), work.activeUntil(time(0, 10, 0)));
        assertEquals(-1, work.activeUntil(time(0, 18, 0)));
    }

    @Test
    public void overnightScheduleCrossesMidnight() {
        // Faqat juma kuni 23:00 dan shanba 07:00 gacha.
        BlockRule night = schedule(23 * 60, 7 * 60, 1 << Calendar.FRIDAY);
        assertTrue(night.isScheduleActiveAt(time(4, 23, 30)));  // Juma kechasi
        assertTrue(night.isScheduleActiveAt(time(5, 6, 59)));   // Shanba ertalab
        assertFalse(night.isScheduleActiveAt(time(5, 7, 0)));
        assertFalse(night.isScheduleActiveAt(time(4, 6, 0)));   // Juma ertalabi - payshanba yoqilmagan
        assertEquals(time(5, 7, 0).getTimeInMillis(), night.activeUntil(time(4, 23, 30)));
    }

    @Test
    public void nextBoundaryIsStartOrEnd() {
        BlockRule work = schedule(9 * 60, 17 * 60, BlockRule.WEEKDAYS);
        assertEquals(time(0, 9, 0).getTimeInMillis(), work.nextBoundary(time(0, 7, 0)));
        assertEquals(time(0, 17, 0).getTimeInMillis(), work.nextBoundary(time(0, 12, 0)));
        // Juma 17:00 dan keyin - dushanba 09:00 (hafta oxiri o'tkazib yuboriladi).
        assertEquals(time(7, 9, 0).getTimeInMillis(), work.nextBoundary(time(4, 18, 0)));
    }

    @Test
    public void disabledOrPausedRuleDoesNotBlock() {
        BlockRule work = schedule(9 * 60, 17 * 60, BlockRule.EVERY_DAY);
        Calendar noon = time(0, 12, 0);
        work.enabled = false;
        assertFalse(work.scheduleBlocks(APP, noon));
        work.enabled = true;
        work.pausedUntil = time(0, 13, 0).getTimeInMillis();
        assertFalse(work.scheduleBlocks(APP, noon));
        assertTrue(work.scheduleBlocks(APP, time(0, 13, 0)));   // To'xtatish tugadi
    }

    @Test
    public void strictestRuleWins() {
        BlockRule work = schedule(9 * 60, 17 * 60, BlockRule.EVERY_DAY);
        BlockRule evening = schedule(9 * 60, 21 * 60, BlockRule.EVERY_DAY);
        evening.id = "evening";
        RuleEngine.Block block = RuleEngine.scheduleBlock(Arrays.asList(work, evening), APP, time(0, 12, 0));
        assertEquals("evening", block.ruleId);                  // 21:00 gacha - qattiqroq
        RuleEngine.Block session = new RuleEngine.Block(RuleEngine.Block.Kind.SESSION, Long.MAX_VALUE, null);
        assertEquals(session, RuleEngine.strictest(Arrays.asList(block, session)));
        assertNull(RuleEngine.strictest(Collections.emptyList()));
    }

    // ---- Ochish soni ----

    private static OpenCounter memoryCounter() {
        Map<String, Integer> map = new HashMap<>();
        return new OpenCounter(new OpenCounter.Storage() {
            public int get(String key) { return map.getOrDefault(key, 0); }
            public void put(String key, int value) { map.put(key, value); }
            public Set<String> keys() { return new java.util.HashSet<>(map.keySet()); }
            public void remove(String key) { map.remove(key); }
        });
    }

    private static BlockRule opens(int max) {
        BlockRule rule = new BlockRule();
        rule.id = "social";
        rule.type = BlockRule.Type.OPEN_LIMIT;
        rule.apps.add(APP);
        rule.maxOpens = max;
        return rule;
    }

    @Test
    public void openLimitCountsAndBlocks() {
        BlockRule social = opens(5);
        OpenCounter counter = memoryCounter();
        Calendar now = time(0, 12, 0);
        int today = LimitRules.dayKey(now);
        assertEquals(5, counter.remaining(today, social));
        for (int i = 0; i < 5; i++) {
            assertTrue(counter.canOpen(today, social));
            counter.countOpen(today, social.id);
        }
        assertEquals(0, counter.remaining(today, social));
        assertEquals(social, RuleEngine.exhaustedOpenRule(Collections.singletonList(social), APP, now, counter));
    }

    @Test
    public void openCountResetsAtMidnight() {
        BlockRule social = opens(2);
        OpenCounter counter = memoryCounter();
        int monday = LimitRules.dayKey(time(0, 23, 59));
        counter.countOpen(monday, social.id);
        counter.countOpen(monday, social.id);
        assertFalse(counter.canOpen(monday, social));
        int tuesday = LimitRules.dayKey(time(1, 0, 0));
        assertEquals(2, counter.remaining(tuesday, social));    // Yangi kun - yana 2 marta
        counter.countOpen(tuesday, social.id);
        assertEquals(0, counter.used(monday, social.id));       // Eski kun tozalandi
    }

    @Test
    public void openLimitOnlyOnSelectedDays() {
        BlockRule social = opens(1);
        social.days = BlockRule.WEEKDAYS;
        OpenCounter counter = memoryCounter();
        Calendar saturday = time(5, 12, 0);
        counter.countOpen(LimitRules.dayKey(saturday), social.id);
        assertNull(RuleEngine.exhaustedOpenRule(Collections.singletonList(social), APP, saturday, counter));
    }
}
