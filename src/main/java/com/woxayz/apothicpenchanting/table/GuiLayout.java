package com.woxayz.apothicpenchanting.table;

/**
 * Penchant's inventory starts at y=90 in a 172px screen. The texture is 32px taller so the stat tracks fit
 * between the enchantment list and the inventory, and the slots move with it.
 */
public final class GuiLayout {
    public static final int STRIP = 32;
    public static final int BACKGROUND_WIDTH = 206;
    public static final int BACKGROUND_HEIGHT = 204;

    public static final int BAR_X = 59;
    public static final int BAR_WIDTH = 140;
    public static final int BAR_INNER_V = 1;
    public static final int BAR_INNER_HEIGHT = 3;
    /** Inner row of each track in the container texture. */
    public static final int[] BAR_Y = {79, 89, 99};
    public static final int BAR_TOP = 78;
    public static final int BAR_SPAN = 24;

    public static final int CURSOR_WIDTH = 4;
    public static final int CURSOR_HEIGHT = 7;

    /** Same place Apothic draws the stat names, just left of the tracks. */
    public static final int LABEL_X = 19;
    public static final int[] LABEL_COLOR = {0x3DB53D, 0xFC5454, 0xA800A8};

    public static final int ITEM_SLOT_X = 15;
    public static final int ITEM_SLOT_Y = 58;
    public static final int INFUSE_WIDTH = 38;
    public static final int INFUSE_HEIGHT = 20;
    /** Just above the item slot, nudged from the first placement. */
    public static final int INFUSE_X = ITEM_SLOT_X + (18 - INFUSE_WIDTH) / 2 + 9;
    public static final int INFUSE_Y = ITEM_SLOT_Y - 23;

    private GuiLayout() {}
}
