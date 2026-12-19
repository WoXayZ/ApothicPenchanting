package com.woxayz.apothicpenchanting.block;

import com.woxayz.apothicpenchanting.ApothicPenchanting;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ApothicPenchanting.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ApothicPenchanting.MOD_ID);

    public static final RegistryObject<PenchantingTableBlock> PENCHANTING_TABLE = BLOCKS.register("apothic_penchanting_table", PenchantingTableBlock::new);

    public static final RegistryObject<PenchantingTableItem> PENCHANTING_TABLE_ITEM = ITEMS.register("apothic_penchanting_table", () -> new PenchantingTableItem(PENCHANTING_TABLE.get(), new Item.Properties()));

    private ModBlocks() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(ModBlocks::creativeTab);
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(PENCHANTING_TABLE_ITEM);
        }
    }
}
