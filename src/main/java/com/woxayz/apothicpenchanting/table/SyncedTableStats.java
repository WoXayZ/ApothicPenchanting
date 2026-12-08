package com.woxayz.apothicpenchanting.table;

public final class SyncedTableStats {
    private static TableStats current = TableStats.EMPTY;
    private static int generation;

    private SyncedTableStats() {}

    public static TableStats get() {
        return current;
    }

    public static int generation() {
        return generation;
    }

    public static void set(TableStats stats) {
        current = stats;
        generation++;
    }

    public static void clear() {
        current = TableStats.EMPTY;
        generation++;
    }
}
