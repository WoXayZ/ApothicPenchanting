package com.woxayz.apothicpenchanting.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import dev.shadowsoffire.apothic_enchanting.library.EnchLibraryTile;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import archives.tater.penchant.registry.PenchantEnchantmentTags;

/**
 * The library may place an enchantment that is not on the item yet, at level 1.
 * A level Penchant is already growing stays where it is.
 */
@Mixin(EnchLibraryTile.class)
public class LibraryExtractMixin {
    @ModifyVariable(method = "extractEnchant", at = @At("HEAD"), argsOnly = true, remap = false)
    private int apothicpenchanting$levelOne(int level, ItemStack stack, Holder<Enchantment> enchantment) {
        if (enchantment.is(PenchantEnchantmentTags.NO_LEVELING)) return level;
        int current = EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(enchantment);
        return current > 0 ? current : 1;
    }
}
