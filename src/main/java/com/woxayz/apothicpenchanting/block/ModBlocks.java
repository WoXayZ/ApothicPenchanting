package com.woxayz.apothicpenchanting.block;

import com.woxayz.apothicpenchanting.ApothicPenchanting;

import dev.shadowsoffire.apothic_enchanting.objects.TooltipBlockItem;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ApothicPenchanting.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ApothicPenchanting.MOD_ID);

    public static final DeferredBlock<PenchantingTableBlock> PENCHANTING_TABLE = BLOCKS.register("apothic_penchanting_table", () -> new PenchantingTableBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.STONE)
            .lightLevel(state -> 7)
            .strength(5.0F, 1200.0F)));

    public static final DeferredItem<TooltipBlockItem> PENCHANTING_TABLE_ITEM = ITEMS.register("apothic_penchanting_table", () -> new TooltipBlockItem(PENCHANTING_TABLE.get(), new Item.Properties()));

    private ModBlocks() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(ModBlocks::creativeTab);
        modBus.addListener(ModBlocks::enchantingTableEntity);
    }

    private static void enchantingTableEntity(BlockEntityTypeAddBlocksEvent event) {
        event.modify(BlockEntityType.ENCHANTING_TABLE, PENCHANTING_TABLE.get());
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(PENCHANTING_TABLE_ITEM);
        }
    }
}
