package com.example.myapplication;

/** Limit yoki maqsadga nisbatan foiz va uning holati. Android'siz test qilinadi. */
class UsageProgress {

    /** Holat: 0-59% yashil, 60-84% sariq, 85% va undan ko'p qizil. */
    enum Level { LOW, MEDIUM, HIGH }

    /** Necha foiz ishlatilgan (pastga yaxlitlab). Limitdan oshsa, 100 dan katta bo'ladi. */
    static int percent(long usedMinutes, int limitMinutes) {
        if (limitMinutes <= 0) {
            return 0;
        }
        return (int) Math.min(999, usedMinutes * 100 / limitMinutes);
    }

    static Level level(int percent) {
        if (percent >= 85) {
            return Level.HIGH;
        }
        if (percent >= 60) {
            return Level.MEDIUM;
        }
        return Level.LOW;
    }
}
