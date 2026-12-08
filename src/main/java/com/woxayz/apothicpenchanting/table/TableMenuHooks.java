package com.woxayz.apothicpenchanting.table;

/** Methods added onto Penchant's menu. A real interface, so other classes can call them without casting to a mixin. */
public interface TableMenuHooks {
    void apothicpenchanting$onClientStats();

    void apothicpenchanting$infuse();

    void apothicpenchanting$setRaven(int eterna, int quanta, int arcana);

    void apothicpenchanting$republish();
}
