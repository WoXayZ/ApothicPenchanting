package com.woxayz.apothicpenchanting.table;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import dev.shadowsoffire.apothic_enchanting.Ench;
import dev.shadowsoffire.apothic_enchanting.table.EnchantmentTableStats;
import dev.shadowsoffire.apothic_enchanting.table.infusion.InfusionRecipe;
import dev.shadowsoffire.apothic_enchanting.table.RavenEnchantingTableBlock;
import dev.shadowsoffire.apothic_enchanting.table.RavenTableStats;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;

import archives.tater.penchant.PenchantCompat;
import archives.tater.penchant.registry.PenchantFlag;
import archives.tater.penchant.util.PenchantmentHelper;

public final class TablePower {
    private TablePower() {}

    public static TableStats compute(Player player, Level level, BlockPos pos, ItemStack stack) {
        EnchantmentTableStats gathered = gather(level, pos, stack.getEnchantmentValue());
        float eterna = gathered.tableEterna();
        float quanta = gathered.quanta();
        float arcana = gathered.arcana();
        boolean raven = level.getBlockState(pos).is(Ench.Blocks.RAVEN_ENCHANTING_TABLE.value());
        int maxEterna = maxEterna(player);
        if (raven && level.getBlockEntity(pos) instanceof EnchantingTableBlockEntity table) {
            RavenTableStats sliders = table.getData(RavenTableStats.TYPE);
            eterna = sliders.eterna();
            quanta = sliders.quanta();
            arcana = sliders.arcana();
        }
        eterna = Math.min(eterna, maxEterna);

        Set<ResourceLocation> blacklist = new HashSet<>();
        gathered.blacklist().forEach(holder -> {
            if (holder.getKey() != null) blacklist.add(holder.getKey().location());
        });

        boolean infusion = InfusionRecipe.findMatch(level, stack, eterna, quanta, arcana) != null;
        return new TableStats(true, eterna, quanta, arcana, gathered.clues(), gathered.treasure(), gathered.stable(), raven, maxEterna, infusion, lecternBooks(level, pos), Set.copyOf(blacklist));
    }

    /**
     * With Penchant's lenient bookshelf module, shelves anywhere in the 7×4×7 count, with or without the air gap.
     * Otherwise Apothic keeps the vanilla ring and the line-of-sight check.
     */
    private static EnchantmentTableStats gather(Level level, BlockPos pos, int itemEnchantability) {
        if (!PenchantFlag.LENIENT_BOOKSHELF_PLACEMENT.isEnabled()) {
            return gatherStats(level, pos, itemEnchantability);
        }
        EnchantmentTableStats.Builder builder = newBuilder(itemEnchantability);
        for (BlockPos offset : offsets()) {
            EnchantmentTableStats.gatherStats(builder, level, pos.offset(offset));
        }
        return builder.build();
    }

    /**
     * Apothic Enchanting 1.6.0 still takes the item enchantability. 1.6.1 dropped that argument.
     * The compile jar is 1.6.0, so the newer methods are resolved at runtime.
     */
    private static EnchantmentTableStats gatherStats(Level level, BlockPos pos, int itemEnchantability) {
        try {
            return EnchantmentTableStats.gatherStats(level, pos, itemEnchantability);
        } catch (NoSuchMethodError ignored) {
            try {
                Method method = EnchantmentTableStats.class.getMethod("gatherStats", LevelReader.class, BlockPos.class);
                return (EnchantmentTableStats) method.invoke(null, level, pos);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Apothic Enchanting gatherStats is missing", e);
            }
        }
    }

    private static EnchantmentTableStats.Builder newBuilder(int itemEnchantability) {
        try {
            return new EnchantmentTableStats.Builder(itemEnchantability);
        } catch (NoSuchMethodError ignored) {
            try {
                Constructor<EnchantmentTableStats.Builder> constructor = EnchantmentTableStats.Builder.class.getConstructor();
                return constructor.newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Apothic Enchanting table stats builder is missing", e);
            }
        }
    }

    private static java.util.List<BlockPos> offsets() {
        if (!PenchantFlag.LENIENT_BOOKSHELF_PLACEMENT.isEnabled()) return EnchantingTableBlock.BOOKSHELF_OFFSETS;
        return PenchantCompat.ENCHIRIDION_INSTALLED
                ? EnchantingTableBlock.BOOKSHELF_OFFSETS
                : PenchantmentHelper.getBookshelfOffsets();
    }

    /** Penchant counts an empty lectern as 3 books, and 4 when it holds a book. Eterna does not include that. */
    private static int lecternBooks(Level level, BlockPos pos) {
        int books = 0;
        for (BlockPos offset : offsets()) {
            if (!EnchantingTableBlock.isValidBookShelf(level, pos, offset)) continue;
            var state = level.getBlockState(pos.offset(offset));
            if (state.hasProperty(net.minecraft.world.level.block.LecternBlock.HAS_BOOK)) {
                books += state.getValue(net.minecraft.world.level.block.LecternBlock.HAS_BOOK) ? 4 : 3;
            }
        }
        return books;
    }

    public static int maxEterna(Player player) {
        return (int) player.getAttributeValue(Ench.Attributes.MAX_ETERNA);
    }

    public static boolean isRaven(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof RavenEnchantingTableBlock;
    }
}
