package com.example.myapplication;

import java.util.Calendar;
import java.util.List;

/**
 * Bir ilovaga bir nechta qoida tushsa, qaysi biri ustun: eng uzoq to'sadigani
 * (eng qattig'i). Masalan, 17:00 gacha jadval va yarim tungacha ochish limiti
 * bo'lsa - ochish limiti. Android'ga bog'liq emas.
 */
class RuleEngine {

    /** To'sish sababi va u qachongacha davom etishi. */
    static class Block {
        enum Kind { SESSION, POMODORO, SCHEDULE, OPEN_LIMIT }

        final Kind kind;
        final long until;      // Long.MAX_VALUE - foydalanuvchi to'xtatmaguncha
        final String ruleId;   // Jadval yoki limit bo'lsa

        Block(Kind kind, long until, String ruleId) {
            this.kind = kind;
            this.until = until;
            this.ruleId = ruleId;
        }
    }

    /** Eng uzoq davom etadigan to'siq. Ro'yxat bo'sh bo'lsa null. */
    static Block strictest(List<Block> blocks) {
        Block best = null;
        for (Block block : blocks) {
            if (block != null && (best == null || block.until > best.until)) {
                best = block;
            }
        }
        return best;
    }

    /** Shu ilovani hozir to'sayotgan jadvallardan eng uzog'i. Bo'lmasa null. */
    static Block scheduleBlock(List<BlockRule> rules, String pkg, Calendar now) {
        Block best = null;
        for (BlockRule rule : rules) {
            if (rule.scheduleBlocks(pkg, now)) {
                long until = rule.activeUntil(now);
                if (best == null || until > best.until) {
                    best = new Block(Block.Kind.SCHEDULE, until, rule.id);
                }
            }
        }
        return best;
    }

    /** Ochish limiti bugun tugagan qoida (shu ilova uchun). Bo'lmasa null. */
    static BlockRule exhaustedOpenRule(List<BlockRule> rules, String pkg, Calendar now,
                                       OpenCounter counter) {
        int day = LimitRules.dayKey(now);
        for (BlockRule rule : rules) {
            if (rule.opensApplyOn(now) && rule.apps.contains(pkg) && !counter.canOpen(day, rule)) {
                return rule;
            }
        }
        return null;
    }

    /** Barcha jadvallar bo'yicha holat o'zgaradigan eng yaqin payt. Bo'lmasa -1. */
    static long nextBoundary(List<BlockRule> rules, Calendar now) {
        long next = -1;
        for (BlockRule rule : rules) {
            if (rule.type == BlockRule.Type.SCHEDULE && rule.enabled) {
                long boundary = rule.nextBoundary(now);
                if (boundary > 0 && (next < 0 || boundary < next)) {
                    next = boundary;
                }
            }
            // To'xtatilgan qoida qayta yoqiladigan payt ham chegara.
            if (rule.pausedUntil > now.getTimeInMillis() && (next < 0 || rule.pausedUntil < next)) {
                next = rule.pausedUntil;
            }
        }
        return next;
    }
}
