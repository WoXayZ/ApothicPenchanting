package com.woxayz.apothicpenchanting.table;

import java.util.HashSet;
import java.util.Set;

import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu;
import dev.shadowsoffire.apotheosis.ench.table.EnchantingRecipe;
import dev.shadowsoffire.apotheosis.ench.table.EnchantingStatRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;

import archives.tater.penchant.registry.PenchantFlag;
import archives.tater.penchant.util.PenchantmentHelper;

public final class TablePower {
    private TablePower() {}

    public static TableStats compute(Player player, Level level, BlockPos pos, ItemStack stack) {
        ApothEnchantmentMenu.TableStats gathered = gather(level, pos, stack.getEnchantmentValue());
        float eterna = gathered.eterna();
        float quanta = gathered.quanta();
        float arcana = gathered.arcana();
        int maxEterna = absoluteMaxEterna();

        Set<ResourceLocation> blacklist = new HashSet<>();
        gathered.blacklist().forEach(enchantment -> {
            ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
            if (id != null) blacklist.add(id);
        });

        boolean infusion = EnchantingRecipe.findMatch(level, stack, eterna, quanta, arcana) != null;
        boolean stable = gathered.rectification() >= 100f;
        return new TableStats(true, eterna, quanta, arcana, gathered.clues(), gathered.treasure(), stable, maxEterna, infusion, lecternBooks(level, pos), Set.copyOf(blacklist));
    }

    /**
     * With Penchant's lenient bookshelf module, shelves anywhere in the 7×4×7 count, with or without the air gap.
     * Otherwise Apotheosis keeps the vanilla ring and the line-of-sight check.
     */
    private static ApothEnchantmentMenu.TableStats gather(Level level, BlockPos pos, int itemEnchantability) {
        if (!PenchantFlag.LENIENT_BOOKSHELF_PLACEMENT.isEnabled()) {
            return ApothEnchantmentMenu.gatherStats(level, pos, itemEnchantability);
        }
        ApothEnchantmentMenu.TableStats.Builder builder = new ApothEnchantmentMenu.TableStats.Builder(itemEnchantability);
        for (BlockPos offset : offsets()) {
            ApothEnchantmentMenu.gatherStats(builder, level, pos.offset(offset));
        }
        return builder.build();
    }

    private static java.util.List<BlockPos> offsets() {
        if (!PenchantFlag.LENIENT_BOOKSHELF_PLACEMENT.isEnabled()) {
            return net.minecraft.world.level.block.EnchantmentTableBlock.BOOKSHELF_OFFSETS;
        }
        return PenchantmentHelper.bookshelfOffsets();
    }

    /** Apotheosis 1.20.1 draws Eterna against the absolute cap, 50. */
    private static int absoluteMaxEterna() {
        return Math.max(50, Math.round(EnchantingStatRegistry.getAbsoluteMaxEterna()));
    }

    /** Penchant counts an empty lectern as 3 books, and 4 when it holds a book. Eterna does not include that. */
    private static int lecternBooks(Level level, BlockPos pos) {
        int books = 0;
        for (BlockPos offset : offsets()) {
            if (!net.minecraft.world.level.block.EnchantmentTableBlock.isValidBookShelf(level, pos, offset)) continue;
            var state = level.getBlockState(pos.offset(offset));
            if (state.hasProperty(LecternBlock.HAS_BOOK)) {
                books += PenchantmentHelper.lecternBookCount(state);
            }
        }
        return books;
    }
}
