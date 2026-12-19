package com.woxayz.apothicpenchanting.table;

import archives.tater.penchant.registry.PenchantEnchantmentTags;
import archives.tater.penchant.util.PenchantmentHelper;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Set;

/**
 * One reading of the table around the player. {@code ready} is false until the server has sent a reading.
 * 15 Eterna, a full ring of vanilla shelves, is 45 books: Penchant's own full table.
 */
public record TableStats(
        boolean ready,
        float eterna,
        float quanta,
        float arcana,
        int clues,
        boolean treasure,
        boolean stable,
        int maxEterna,
        boolean infusion,
        int lecternBooks,
        Set<ResourceLocation> blacklist
) {
    public static final TableStats EMPTY = new TableStats(false, 0, 0, 0, 0, false, false, 50, false, 0, Set.of());

    public int books() {
        return Math.round(eterna * 3f) + lecternBooks;
    }

    public boolean allows(Enchantment enchantment, ItemStack stack) {
        if (!ready) return true;
        if (PenchantmentHelper.hasEnchantment(stack, enchantment)) return true;
        ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
        if (id != null && blacklist.contains(id)) return false;
        if (enchantment.isTreasureOnly() && !treasure) return false;
        if (PenchantEnchantmentTags.isUnique(enchantment) && arcana < 75f) return false;
        if (PenchantEnchantmentTags.isRare(enchantment) && arcana < 25f) return false;
        return true;
    }

    /** Treasure shelf puts treasure enchantments on the list as if the table already knew them. */
    public boolean grants(Enchantment enchantment, ItemStack stack) {
        return ready && treasure && enchantment.isTreasureOnly() && allows(enchantment, stack);
    }
}
