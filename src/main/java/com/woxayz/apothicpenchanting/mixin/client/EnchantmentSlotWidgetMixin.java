package com.woxayz.apothicpenchanting.mixin.client;

import com.woxayz.apothicpenchanting.client.ClueText;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.enchantment.Enchantment;

import archives.tater.penchant.client.gui.widget.EnchantmentSlotWidget;
import archives.tater.penchant.util.PenchantmentHelper;

@Mixin(value = EnchantmentSlotWidget.class, remap = false)
public class EnchantmentSlotWidgetMixin {
    @Unique private static final String PRIVATE_INIT = "<init>(IILnet/minecraft/world/item/enchantment/Enchantment;Ljava/util/List;ZZZZZZZZZLjava/lang/Runnable;)V";

    @Shadow @Mutable private Component text;

    @Redirect(method = PRIVATE_INIT, at = @At(value = "INVOKE", target = "Ljava/lang/String;substring(II)Ljava/lang/String;"))
    private String apothicpenchanting$longerName(String name, int start, int end) {
        float fraction = ClueText.fraction();
        if (fraction <= 0f) return "";
        int shown = Mth.clamp(Math.round(name.length() * fraction), 1, name.length());
        return name.substring(0, shown);
    }

    @Inject(method = PRIVATE_INIT, at = @At("RETURN"))
    private void apothicpenchanting$fullName(int x, int y, Enchantment enchantment, List<Enchantment> incompatible, boolean remove, boolean showXpCost, boolean showBookCost, boolean canUse, boolean alreadyAdded, boolean hasIngredient, boolean hasEnoughBooks, boolean hasEnoughXp, boolean isUnlocked, Runnable onClick, CallbackInfo ci) {
        if (!isUnlocked && !alreadyAdded && ClueText.hidden()) {
            text = Component.empty();
            ((EnchantmentSlotWidget) (Object) this).setTooltip(Tooltip.create(Component.translatable("widget.penchant.enchantment_slot.tooltip.locked").withStyle(ChatFormatting.RED)));
            return;
        }
        if (isUnlocked || alreadyAdded || ClueText.fraction() < 1f) return;
        ((EnchantmentSlotWidget) (Object) this).setTooltip(Tooltip.create(PenchantmentHelper.getName(enchantment).copy().withStyle(ChatFormatting.GRAY)
                .append(Component.literal("\n"))
                .append(Component.translatable("widget.penchant.enchantment_slot.tooltip.locked").withStyle(ChatFormatting.RED))));
    }
}
