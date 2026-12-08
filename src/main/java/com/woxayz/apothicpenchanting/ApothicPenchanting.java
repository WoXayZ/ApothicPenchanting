package com.woxayz.apothicpenchanting;

import java.util.function.Supplier;

import com.woxayz.apothicpenchanting.block.ModBlocks;
import com.woxayz.apothicpenchanting.network.ApothicPenchantNetworking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.world.item.ItemStack;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(ApothicPenchanting.MOD_ID)
public class ApothicPenchanting {
    public static final String MOD_ID = "apothicpenchanting";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);
    public static final Supplier<AttachmentType<ItemStack>> STORED_BOOKS = ATTACHMENTS.register("stored_books", () -> AttachmentType.builder(() -> ItemStack.EMPTY)
            .serialize(ItemStack.OPTIONAL_CODEC)
            .copyHandler((stack, holder, lookup) -> stack.copy())
            .build());

    public ApothicPenchanting(IEventBus modBus, ModContainer container) {
        LOGGER.info("Apothic Penchanting is present");
        ATTACHMENTS.register(modBus);
        ModBlocks.register(modBus);
        modBus.addListener(ApothicPenchantNetworking::register);
    }
}
