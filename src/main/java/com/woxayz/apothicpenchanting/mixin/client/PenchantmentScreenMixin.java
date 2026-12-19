package com.woxayz.apothicpenchanting.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.woxayz.apothicpenchanting.client.InfuseButton;
import com.woxayz.apothicpenchanting.client.StatStripWidget;
import com.woxayz.apothicpenchanting.network.RequestStatsPayload;
import com.woxayz.apothicpenchanting.table.GuiLayout;
import com.woxayz.apothicpenchanting.table.SyncedTableStats;
import com.woxayz.apothicpenchanting.table.TableMenuHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import net.neoforged.neoforge.network.PacketDistributor;

import archives.tater.penchant.client.gui.ScrollbarComponent;
import archives.tater.penchant.client.gui.screen.PenchantmentScreen;
import archives.tater.penchant.client.gui.widget.EnchantmentSlotWidget;
import archives.tater.penchant.client.gui.widget.SearchBox;
import archives.tater.penchant.menu.PenchantmentMenu;

@Mixin(PenchantmentScreen.class)
public abstract class PenchantmentScreenMixin {
    @Unique private static final ResourceLocation apothicpenchanting$BACKGROUND = ResourceLocation.fromNamespaceAndPath("apothicpenchanting", "textures/gui/container/enchanting_table.png");
    @Unique private int apothicpenchanting$seen = -1;

    @Shadow private ScrollbarComponent scrollbar;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void apothicpenchanting$grow(PenchantmentMenu menu, Inventory inventory, Component title, CallbackInfo ci) {
        ContainerScreenFields screen = (ContainerScreenFields) (Object) this;
        screen.apothicpenchanting$imageHeight(screen.apothicpenchanting$imageHeight() + GuiLayout.EXTRA);
        screen.apothicpenchanting$inventoryLabelY(screen.apothicpenchanting$imageHeight() - 94);
    }

    @Inject(method = "init()V", at = @At("RETURN"))
    private void apothicpenchanting$strip(CallbackInfo ci) {
        PenchantmentScreen screen = (PenchantmentScreen) (Object) this;
        ContainerScreenFields fields = (ContainerScreenFields) (Object) this;
        apothicpenchanting$lowerList(screen);
        var stats = SyncedTableStats.get();
        apothicpenchanting$addWidget(new StatStripWidget(
                fields.apothicpenchanting$leftPos() + GuiLayout.BAR_X,
                fields.apothicpenchanting$topPos() + GuiLayout.BAR_TOP - 1,
                GuiLayout.BAR_WIDTH,
                28));
        InfuseButton infuse = apothicpenchanting$addWidget(new InfuseButton(
                fields.apothicpenchanting$leftPos() + GuiLayout.INFUSE_X,
                fields.apothicpenchanting$topPos() + GuiLayout.INFUSE_Y,
                screen.getMenu()));
        boolean enchanting = screen.getMenu().isEnchanting() && !screen.getMenu().isDisenchanting();
        var player = screen.getMinecraft().player;
        var stack = screen.getMenu().getEnchantingStack();
        var level = screen.getMinecraft().level;
        var match = level == null ? null : dev.shadowsoffire.apothic_enchanting.table.infusion.InfusionRecipe.findMatch(level, stack, stats.eterna(), stats.quanta(), stats.arcana());
        int cost = match == null ? 1 : Math.max(1, (int) Math.ceil(match.getRequirements().eterna()));
        boolean canPay = player != null && (player.isCreative() || (!screen.getMenu().getIngredientStack().isEmpty() && player.experienceLevel >= cost));
        infuse.active = enchanting && match != null && canPay;
        apothicpenchanting$seen = SyncedTableStats.generation();
        if (!stats.ready()) PacketDistributor.sendToServer(RequestStatsPayload.INSTANCE);
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void apothicpenchanting$barScroll(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (StatStripWidget.scrollAt(mouseX, mouseY, scrollY)) cir.setReturnValue(true);
    }

    @Inject(method = "containerTick", at = @At("TAIL"))
    private void apothicpenchanting$refresh(CallbackInfo ci) {
        if (SyncedTableStats.generation() == apothicpenchanting$seen) return;
        if (screen().getMenu() instanceof TableMenuHooks hooks) hooks.apothicpenchanting$onClientStats();
    }

    @WrapOperation(
            method = "renderBg",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V")
    )
    private void apothicpenchanting$splitBackground(GuiGraphics graphics, ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, Operation<Void> original) {
        if (!texture.equals(ResourceLocation.fromNamespaceAndPath("penchant", "textures/gui/container/enchanting_table.png"))) {
            original.call(graphics, texture, x, y, u, v, width, height, textureWidth, textureHeight);
            return;
        }
        graphics.blit(apothicpenchanting$BACKGROUND, x, y, 0, 0, GuiLayout.BACKGROUND_WIDTH, GuiLayout.BACKGROUND_HEIGHT, 256, 256);
        StatStripWidget.paint(graphics, x, y);
    }

    @ModifyConstant(method = "renderBg", constant = @Constant(intValue = 23))
    private int apothicpenchanting$lowerBookCount(int original) {
        return original + GuiLayout.HEADER;
    }

    @ModifyConstant(method = "renderBook", constant = @Constant(intValue = 19, ordinal = 0))
    private int apothicpenchanting$lowerBook(int original) {
        return original + GuiLayout.HEADER;
    }

    @Unique
    private void apothicpenchanting$lowerList(PenchantmentScreen screen) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof SearchBox || child instanceof EnchantmentSlotWidget) {
                AbstractWidget widget = (AbstractWidget) child;
                widget.setY(widget.getY() + GuiLayout.HEADER);
            }
        }
        ScrollbarFields bar = (ScrollbarFields) (Object) scrollbar;
        bar.apothicpenchanting$y(bar.apothicpenchanting$y() + GuiLayout.HEADER);
        bar.apothicpenchanting$regionY(bar.apothicpenchanting$regionY() + GuiLayout.HEADER);
    }

    @Unique
    private PenchantmentScreen screen() {
        return (PenchantmentScreen) (Object) this;
    }

    @Unique
    private <T extends GuiEventListener & Renderable & NarratableEntry> T apothicpenchanting$addWidget(T widget) {
        return ((ScreenWidgets) (Object) this).apothicpenchanting$addRenderableWidget(widget);
    }
}
