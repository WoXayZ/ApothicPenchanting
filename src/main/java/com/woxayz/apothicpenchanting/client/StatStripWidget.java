package com.woxayz.apothicpenchanting.client;

import com.woxayz.apothicpenchanting.table.GuiLayout;
import com.woxayz.apothicpenchanting.table.SyncedTableStats;
import com.woxayz.apothicpenchanting.table.TableStats;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Hit target over the three tracks. The tracks themselves are part of the container texture. */
public class StatStripWidget extends AbstractWidget {
    private static final ResourceLocation ETERNA = sprite("eterna");
    private static final ResourceLocation QUANTA = sprite("quanta");
    private static final ResourceLocation ARCANA = sprite("arcana");
    private static final ResourceLocation[] FILLS = {ETERNA, QUANTA, ARCANA};
    private static final String[] KEYS = {
            "gui.apothicpenchanting.eterna",
            "gui.apothicpenchanting.quanta",
            "gui.apothicpenchanting.arcana"
    };

    private static StatStripWidget active;
    private String shownTip = "";

    public StatStripWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        active = this;
    }

    public static boolean scrollAt(double mouseX, double mouseY, double scrollY) {
        return false;
    }

    public static void paint(GuiGraphics graphics, int guiLeft, int guiTop) {
        var font = Minecraft.getInstance().font;
        for (int row = 0; row < 3; row++) {
            graphics.drawString(font, Component.translatable(KEYS[row]), guiLeft + GuiLayout.LABEL_X, guiTop + GuiLayout.BAR_Y[row] - 3, GuiLayout.LABEL_COLOR[row], false);
        }
        TableStats stats = SyncedTableStats.get();
        if (!stats.ready()) return;
        for (int row = 0; row < 3; row++) {
            float value = value(stats, row);
            int scale = scale(stats, row);
            int fill = scale <= 0 ? 0 : Math.round(GuiLayout.BAR_WIDTH * Mth.clamp(value / scale, 0f, 1f));
            int x = guiLeft + GuiLayout.BAR_X;
            int y = guiTop + GuiLayout.BAR_Y[row];
            if (fill > 0) {
                graphics.blit(FILLS[row], x, y, 0, GuiLayout.BAR_INNER_V, fill, GuiLayout.BAR_INNER_HEIGHT, 140, 5);
            }
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        TableStats stats = SyncedTableStats.get();
        int row = rowAt(mouseY);
        if (!isHovered() || row < 0 || !stats.ready()) {
            if (!shownTip.isEmpty()) {
                shownTip = "";
                setTooltip(null);
            }
            return;
        }
        String shown = row == 0 ? trim(value(stats, row)) + " / " + scale(stats, row) : trim(value(stats, row));
        MutableComponent line = Component.translatable("gui.apothicpenchanting.stat_line", Component.translatable(KEYS[row]), Component.literal(shown));
        if (row == 0 && stats.stable()) {
            line.append("\n").append(Component.translatable("gui.apothicpenchanting.stable"));
        }
        String tip = line.getString();
        if (!tip.equals(shownTip)) {
            shownTip = tip;
            setTooltip(Tooltip.create(line));
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    private static float value(TableStats stats, int row) {
        return switch (row) {
            case 0 -> stats.eterna();
            case 1 -> stats.quanta();
            default -> stats.arcana();
        };
    }

    private static int scale(TableStats stats, int row) {
        if (row == 0) return Math.max(1, stats.maxEterna());
        return 100;
    }

    private int rowAt(double mouseY) {
        int local = (int) (mouseY - getY());
        int row = local / 10;
        return row >= 0 && row < 3 ? row : -1;
    }

    private static String trim(float value) {
        if (Math.abs(value - Math.round(value)) < 0.05f) return Integer.toString(Math.round(value));
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    private static ResourceLocation sprite(String name) {
        return new ResourceLocation("apothicpenchanting", "textures/gui/sprites/" + name + ".png");
    }
}
