package com.woxayz.apothicpenchanting;

import com.woxayz.apothicpenchanting.block.ModBlocks;
import com.woxayz.apothicpenchanting.mixin.BlockEntityTypeAccess;
import com.woxayz.apothicpenchanting.network.ApothicPenchantNetworking;
import com.woxayz.apothicpenchanting.table.StoredBooks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ApothicPenchanting.MOD_ID)
public class ApothicPenchanting {
    public static final String MOD_ID = "apothicpenchanting";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public ApothicPenchanting() {
        LOGGER.info("Apothic Penchanting is present");
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(modBus);
        modBus.addListener(StoredBooks::registerCapability);
        modBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, StoredBooks::attach);
        ApothicPenchantNetworking.register();
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Vanilla stores this set as an immutable copy. The table block has to be added through a new set.
            BlockEntityTypeAccess type = (BlockEntityTypeAccess) BlockEntityType.ENCHANTING_TABLE;
            Set<Block> blocks = new HashSet<>(type.apothicpenchanting$validBlocks());
            blocks.add(ModBlocks.PENCHANTING_TABLE.get());
            type.apothicpenchanting$validBlocks(blocks);
        });
    }
}
