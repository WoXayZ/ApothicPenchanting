package com.woxayz.apothicpenchanting.client;

import com.woxayz.apothicpenchanting.table.SyncedTableStats;

public final class ClueText {
    private ClueText() {}

    /**
     * Penchant shows the first two thirds. Each clue reveals another ninth.
     * The table starts at one clue, so a shelf of -1 lands on zero and hides the name.
     */
    public static boolean hidden() {
        var stats = SyncedTableStats.get();
        return stats.ready() && stats.clues() <= 0;
    }

    public static float fraction() {
        if (hidden()) return 0f;
        return Math.min(1f, 2f / 3f + Math.max(SyncedTableStats.get().clues(), 0) / 9f);
    }
}
