package com.woxayz.apothicpenchanting.client;

import com.woxayz.apothicpenchanting.ApothicPenchanting;
import com.woxayz.apothicpenchanting.network.SetRavenPayload;
import com.woxayz.apothicpenchanting.table.GuiLayout;
import com.woxayz.apothicpenchanting.table.SyncedTableStats;
import com.woxayz.apothicpenchanting.table.TableStats;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import net.neoforged.neoforge.network.PacketDistributor;

/** Hit target over the three tracks. The tracks themselves are part of the container texture. */
public class StatStripWidget extends AbstractWidget {
    private static final ResourceLocation ETERNA = sprite("eterna");
    private static final ResourceLocation QUANTA = sprite("quanta");
    private static final ResourceLocation ARCANA = sprite("arcana");
    private static final ResourceLocation ETERNA_CURSOR = sprite("eterna_cursor");
    private static final ResourceLocation QUANTA_CURSOR = sprite("quanta_cursor");
    private static final ResourceLocation ARCANA_CURSOR = sprite("arcana_cursor");
    private static final ResourceLocation[] FILLS = {ETERNA, QUANTA, ARCANA};
    private static final ResourceLocation[] CURSORS = {ETERNA_CURSOR, QUANTA_CURSOR, ARCANA_CURSOR};
    private static final String[] KEYS = {
            "gui.apothicpenchanting.eterna",
            "gui.apothicpenchanting.quanta",
            "gui.apothicpenchanting.arcana"
    };

    private static TableStats drag;
    private static int dragGeneration = -1;

    private int dragging = -1;
    private float dragEterna;
    private float dragQuanta;
    private float dragArcana;

    private static StatStripWidget active;

    public StatStripWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        active = this;
    }

    public static boolean scrollAt(double mouseX, double mouseY, double scrollY) {
        return active != null && active.mouseScrolled(mouseX, mouseY, 0, scrollY);
    }

    public static void paint(GuiGraphics graphics, int guiLeft, int guiTop) {
        var font = Minecraft.getInstance().font;
        for (int row = 0; row < 3; row++) {
            graphics.drawString(font, Component.translatable(KEYS[row]), guiLeft + GuiLayout.LABEL_X, guiTop + GuiLayout.BAR_Y[row] - 3, GuiLayout.LABEL_COLOR[row], false);
        }
        TableStats stats = shown();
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
            if (stats.raven()) {
                int cursorX = Mth.clamp(x + fill - GuiLayout.CURSOR_WIDTH / 2, x, x + GuiLayout.BAR_WIDTH - GuiLayout.CURSOR_WIDTH);
                graphics.blit(CURSORS[row], cursorX, y - 2, 0, 0, GuiLayout.CURSOR_WIDTH, GuiLayout.CURSOR_HEIGHT, 4, 7);
            }
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        TableStats stats = shown();
        int row = rowAt(mouseY);
        if (!isHovered() || row < 0 || !stats.ready()) {
            setTooltip(null);
            return;
        }
        MutableComponent line = Component.translatable("gui.apothicpenchanting.stat_line", Component.translatable(KEYS[row]), Component.literal(trim(value(stats, row))));
        if (row == 0 && stats.stable()) {
            line.append("\n").append(Component.translatable("gui.apothicpenchanting.stable"));
        }
        setTooltip(Tooltip.create(line));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        TableStats stats = SyncedTableStats.get();
        if (!stats.raven() || button != 0 || !isMouseOver(mouseX, mouseY)) return false;
        int row = rowAt(mouseY);
        if (row < 0) return false;
        dragging = row;
        dragEterna = stats.eterna();
        dragQuanta = stats.quanta();
        dragArcana = stats.arcana();
        dragGeneration = SyncedTableStats.generation();
        apply(row, mouseX);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging < 0 || button != 0) return false;
        apply(dragging, mouseX);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        TableStats stats = shown();
        if (!stats.raven() || scrollY == 0 || !isMouseOver(mouseX, mouseY)) return false;
        int row = rowAt(mouseY);
        if (row < 0) return false;
        int step = (int) Math.signum(scrollY) * (Screen.hasShiftDown() ? 10 : 1);
        float eterna = stats.eterna();
        float quanta = stats.quanta();
        float arcana = stats.arcana();
        if (row == 0) eterna = Mth.clamp(eterna + step, 0, scale(stats, 0));
        else if (row == 1) quanta = Mth.clamp(quanta + step, 0, 100);
        else arcana = Mth.clamp(arcana + step, 0, 100);
        dragEterna = eterna;
        dragQuanta = quanta;
        dragArcana = arcana;
        drag = new TableStats(stats.ready(), eterna, quanta, arcana, stats.clues(), stats.treasure(), stats.stable(), true, stats.maxEterna(), stats.infusion(), stats.lecternBooks(), stats.blacklist());
        dragGeneration = SyncedTableStats.generation();
        PacketDistributor.sendToServer(new SetRavenPayload(Math.round(eterna), Math.round(quanta), Math.round(arcana)));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging < 0 || button != 0) return false;
        apply(dragging, mouseX);
        dragging = -1;
        PacketDistributor.sendToServer(new SetRavenPayload(Math.round(dragEterna), Math.round(dragQuanta), Math.round(dragArcana)));
        return true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    private void apply(int row, double mouseX) {
        TableStats stats = SyncedTableStats.get();
        float t = Mth.clamp((float) (mouseX - getX()) / GuiLayout.BAR_WIDTH, 0f, 1f);
        float value = t * scale(stats, row);
        if (row == 0) dragEterna = value;
        else if (row == 1) dragQuanta = value;
        else dragArcana = value;
        drag = new TableStats(stats.ready(), dragEterna, dragQuanta, dragArcana, stats.clues(), stats.treasure(), stats.stable(), true, stats.maxEterna(), stats.infusion(), stats.lecternBooks(), stats.blacklist());
        dragGeneration = SyncedTableStats.generation();
    }

    public static TableStats shown() {
        TableStats stats = SyncedTableStats.get();
        if (drag == null || dragGeneration != SyncedTableStats.generation()) {
            drag = null;
            return stats;
        }
        return drag;
    }

    private static float value(TableStats stats, int row) {
        return switch (row) {
            case 0 -> stats.eterna();
            case 1 -> stats.quanta();
            default -> stats.arcana();
        };
    }

    private static int scale(TableStats stats, int row) {
        if (row == 0 && stats.raven()) return Math.max(1, stats.maxEterna());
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
        return ResourceLocation.fromNamespaceAndPath(ApothicPenchanting.MOD_ID, "textures/gui/sprites/" + name + ".png");
    }
}
