package com.woxayz.apothicpenchanting.table;

import archives.tater.penchant.util.PenchantmentHelper;
import archives.tater.penchant.registry.PenchantEnchantmentTags;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Set;

/**
 * One reading of the table around the player. {@code ready} is false until the server has sent a reading.
 * 30 Eterna, a full ring of vanilla shelves, is 45 books: Penchant's own full table.
 */
public record TableStats(
        boolean ready,
        float eterna,
        float quanta,
        float arcana,
        int clues,
        boolean treasure,
        boolean stable,
        boolean raven,
        int maxEterna,
        boolean infusion,
        int lecternBooks,
        Set<ResourceLocation> blacklist
) {
    public static final TableStats EMPTY = new TableStats(false, 0, 0, 0, 0, false, false, false, 100, false, 0, Set.of());

    public int books() {
        return Math.round(eterna * 1.5f) + lecternBooks;
    }

    public boolean allows(Holder<Enchantment> enchantment, ItemStack stack) {
        if (!ready) return true;
        if (PenchantmentHelper.hasEnchantment(stack, enchantment)) return true;
        ResourceLocation id = enchantment.getKey() == null ? null : enchantment.getKey().location();
        if (id != null && blacklist.contains(id)) return false;
        if (enchantment.is(EnchantmentTags.TREASURE) && !treasure) return false;
        if (enchantment.is(PenchantEnchantmentTags.UNIQUE) && arcana < 75f) return false;
        if (enchantment.is(PenchantEnchantmentTags.RARE) && arcana < 25f) return false;
        return true;
    }

    /** Treasure shelf puts treasure enchantments on the list as if the table already knew them. */
    public boolean grants(Holder<Enchantment> enchantment, ItemStack stack) {
        return ready && treasure && enchantment.is(EnchantmentTags.TREASURE) && allows(enchantment, stack);
    }
}
