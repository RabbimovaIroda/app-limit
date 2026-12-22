package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** LimitStore'ni haqiqiy xotira bilan, lekin soxta sana bilan tekshiradi. */
@RunWith(AndroidJUnit4.class)
public class LimitStoreTest {

    // Haqiqiy limitlarga tegmaslik uchun alohida fayl.
    private static final String FILE = "limits_test";
    private static final String APP = "com.example.instagram";

    private Context context;
    private int day = 20261231;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteSharedPreferences(FILE);
    }

    @After
    public void tearDown() {
        context.deleteSharedPreferences(FILE);
    }

    /** Har safar yangi obyekt: ilova qayta ochilgandek. */
    private LimitStore store() {
        return new LimitStore(context, FILE, () -> day, () -> day + 1);
    }

    @Test
    public void increaseStartsNextDay() {
        store().requestLimit(APP, 30);
        assertFalse(store().requestLimit(APP, 120));
        assertEquals(30, store().getLimit(APP));
        assertTrue(store().hasPending(APP));

        day++; // Yarim tun o'tdi.
        assertEquals(120, store().getLimit(APP));
        assertFalse(store().hasPending(APP));
    }

    @Test
    public void removalStartsNextDay() {
        store().requestLimit(APP, 30);
        store().requestLimit(APP, LimitStore.NO_LIMIT);
        assertEquals(30, store().getLimit(APP));

        day++;
        assertEquals(LimitStore.NO_LIMIT, store().getLimit(APP));
    }

    @Test
    public void decreaseCancelsPendingIncrease() {
        store().requestLimit(APP, 60);
        store().requestLimit(APP, 120);
        assertTrue(store().requestLimit(APP, 30));

        day++;
        assertEquals(30, store().getLimit(APP));
    }

    @Test
    public void pendingIsAppliedEvenAfterSeveralDays() {
        store().requestLimit(APP, 30);
        store().requestLimit(APP, 60);
        day += 5;
        assertEquals(60, store().getLimit(APP));
    }
}
