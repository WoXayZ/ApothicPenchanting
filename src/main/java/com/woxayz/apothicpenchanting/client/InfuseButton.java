package com.woxayz.apothicpenchanting.client;

import com.woxayz.apothicpenchanting.network.ApothicPenchantNetworking;
import com.woxayz.apothicpenchanting.network.InfusePayload;
import com.woxayz.apothicpenchanting.table.GuiLayout;
import com.woxayz.apothicpenchanting.table.SyncedTableStats;
import com.woxayz.apothicpenchanting.table.TableStats;

import dev.shadowsoffire.apotheosis.ench.table.EnchantingRecipe;
import dev.shadowsoffire.apotheosis.ench.table.EnchantingStatRegistry;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import archives.tater.penchant.menu.PenchantmentMenu;

public class InfuseButton extends AbstractWidget {
    private static final ResourceLocation BUTTON = sprite("button");
    private static final ResourceLocation BUTTON_HOVER = sprite("button_highlighted");
    private static final ResourceLocation BUTTON_OFF = sprite("button_disabled");
    private static final ResourceLocation ICON_ON = sprite("infuse_on");
    private static final ResourceLocation ICON_OFF = sprite("infuse_off");
    private static final int ICON_WIDTH = 12;
    private static final int ICON_HEIGHT = 15;

    private final PenchantmentMenu menu;
    private String shownTip = "";

    public InfuseButton(int x, int y, PenchantmentMenu menu) {
        super(x, y, GuiLayout.INFUSE_WIDTH, GuiLayout.INFUSE_HEIGHT, Component.empty());
        this.menu = menu;
        setTooltipDelay(0);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Offer offer = offer();
        if (offer == null) return;
        active = offer.ready;
        graphics.blit(active ? (isHovered() ? BUTTON_HOVER : BUTTON) : BUTTON_OFF, getX(), getY(), 0, 0, width, height, width, height);
        graphics.blit(active ? ICON_ON : ICON_OFF, getX() + (width - ICON_WIDTH) / 2, getY() + (height - ICON_HEIGHT) / 2, 0, 0, ICON_WIDTH, ICON_HEIGHT, ICON_WIDTH, ICON_HEIGHT);
        String tip = offer.tip.getString();
        if (!tip.equals(shownTip)) {
            shownTip = tip;
            setTooltip(Tooltip.create(offer.tip));
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return offer() != null && super.isMouseOver(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && active && isMouseOver(mouseX, mouseY)) {
            ApothicPenchantNetworking.sendToServer(InfusePayload.INSTANCE);
            return true;
        }
        return false;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    private Offer offer() {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        ItemStack stack = menu.getEnchantingStack();
        if (player == null || minecraft.level == null || stack.isEmpty() || !menu.isEnchanting() || menu.isDisenchanting()) return null;
        TableStats stats = SyncedTableStats.get();
        EnchantingRecipe recipe = EnchantingRecipe.findItemMatch(minecraft.level, stack);
        if (recipe == null) return null;
        EnchantingStatRegistry.Stats required = recipe.getRequirements();
        int cost = Math.max(1, (int) Math.ceil(required.eterna()));
        boolean statsMet = EnchantingRecipe.findMatch(minecraft.level, stack, stats.eterna(), stats.quanta(), stats.arcana()) != null;
        boolean canPay = player.isCreative() || (!menu.getIngredientStack().isEmpty() && player.experienceLevel >= cost);
        MutableComponent text = requirements(recipe, stats.maxEterna());
        if (statsMet && canPay) {
            text = recipe.getOutput().getHoverName().copy().append("\n").append(text);
        } else if (!player.isCreative()) {
            if (menu.getIngredientStack().isEmpty()) {
                text.append("\n").append(Component.translatable("gui.apothicpenchanting.missing_lapis").withStyle(ChatFormatting.GRAY));
            }
            if (player.experienceLevel < cost) {
                text.append("\n").append(Component.translatable("gui.apothicpenchanting.missing_levels", cost).withStyle(ChatFormatting.GRAY));
            }
        }
        return new Offer(statsMet && canPay, text);
    }

    /** Same lines JEI draws when a stat track of an infusion recipe is hovered. */
    private static MutableComponent requirements(EnchantingRecipe recipe, int maxEterna) {
        EnchantingStatRegistry.Stats min = recipe.getRequirements();
        EnchantingStatRegistry.Stats max = recipe.getMaxRequirements();
        MutableComponent text = Component.empty();
        text.append(Component.translatable("gui.apotheosis.enchant.eterna").withStyle(ChatFormatting.GREEN));
        eterna(text, min.eterna(), max.eterna(), maxEterna);
        text.append("\n").append(Component.translatable("gui.apotheosis.enchant.quanta").withStyle(ChatFormatting.RED));
        percent(text, min.quanta(), max.quanta());
        text.append("\n").append(Component.translatable("gui.apotheosis.enchant.arcana").withStyle(ChatFormatting.DARK_PURPLE));
        percent(text, min.arcana(), max.arcana());
        return text;
    }

    private static void eterna(MutableComponent text, float min, float max, int cap) {
        if (Float.compare(min, max) == 0) {
            text.append("\n").append(Component.translatable("info.apotheosis.eterna_exact", min, cap).withStyle(ChatFormatting.GRAY));
        } else {
            text.append("\n").append(Component.translatable("info.apotheosis.eterna_at_least", min, cap).withStyle(ChatFormatting.GRAY));
            if (max > -1f) {
                text.append("\n").append(Component.translatable("info.apotheosis.eterna_at_most", max, cap).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private static void percent(MutableComponent text, float min, float max) {
        if (Float.compare(min, max) == 0) {
            text.append("\n").append(Component.translatable("info.apotheosis.percent_exact", min).withStyle(ChatFormatting.GRAY));
        } else {
            text.append("\n").append(Component.translatable("info.apotheosis.percent_at_least", min).withStyle(ChatFormatting.GRAY));
            if (max > -1f) {
                text.append("\n").append(Component.translatable("info.apotheosis.percent_at_most", max).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private static ResourceLocation sprite(String name) {
        return new ResourceLocation("apothicpenchanting", "textures/gui/sprites/" + name + ".png");
    }

    private record Offer(boolean ready, Component tip) {}
}
