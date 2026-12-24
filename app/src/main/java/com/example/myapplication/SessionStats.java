package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;

/**
 * Bloklash seanslari statistikasi (Insights uchun). Android'ga bog'liq emas.
 *
 * Tarixdagi har bir yozuv: "boshlandi:tugadi:fokus:tur". Tur "s" - tezkor bloklash,
 * "p" - pomodoro. Pomodoroda fokus = faqat fokus bosqichlari (tanaffuslarsiz).
 * Eski yozuvlar "boshlandi:tugadi" ko'rinishida: ular tezkor bloklash deb olinadi.
 */
class SessionStats {

    static final class Entry {
        final long start;
        final long end;
        final long focus;
        final boolean pomodoro;

        Entry(long start, long end, long focus, boolean pomodoro) {
            this.start = start;
            this.end = end;
            this.focus = focus;
            this.pomodoro = pomodoro;
        }

        String format() {
            return start + ":" + end + ":" + focus + ":" + (pomodoro ? "p" : "s");
        }
    }

    /** Bir kunlik natija. */
    static final class Day {
        int sessions;
        long quickMillis;
        long pomodoroMillis;
        long longestMillis;

        long focusMillis() {
            return quickMillis + pomodoroMillis;
        }
    }

    static Entry parse(String item) {
        String[] parts = item.split(":");
        try {
            if (parts.length == 2) {
                long start = Long.parseLong(parts[0]);
                long end = Long.parseLong(parts[1]);
                return new Entry(start, end, end - start, false);
            }
            if (parts.length == 4) {
                return new Entry(Long.parseLong(parts[0]), Long.parseLong(parts[1]),
                        Long.parseLong(parts[2]), "p".equals(parts[3]));
            }
        } catch (NumberFormatException e) {
            // Buzilgan yozuv: tashlab ketamiz.
        }
        return null;
    }

    static List<Entry> parseAll(String history) {
        List<Entry> entries = new ArrayList<>();
        for (String item : history.split(",")) {
            Entry entry = parse(item);
            if (entry != null && entry.end > entry.start) {
                entries.add(entry);
            }
        }
        return entries;
    }

    /**
     * [dayStart, dayEnd) oralig'idagi seanslar. Tezkor bloklash yarim tundan o'tsa,
     * har bir kunga o'z qismi tushadi. Pomodoro boshlangan kuniga yoziladi.
     */
    static Day forDay(List<Entry> entries, long dayStart, long dayEnd) {
        Day day = new Day();
        for (Entry entry : entries) {
            if (entry.pomodoro) {
                if (entry.start >= dayStart && entry.start < dayEnd) {
                    day.sessions++;
                    day.pomodoroMillis += entry.focus;
                    day.longestMillis = Math.max(day.longestMillis, entry.focus);
                }
            } else {
                long overlap = Math.min(entry.end, dayEnd) - Math.max(entry.start, dayStart);
                if (overlap > 0) {
                    day.sessions++;
                    day.quickMillis += overlap;
                    day.longestMillis = Math.max(day.longestMillis, overlap);
                }
            }
        }
        return day;
    }
}
