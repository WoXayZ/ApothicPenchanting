package com.woxayz.apothicpenchanting.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.neoforged.neoforge.common.util.InsertableLinkedOpenCustomHashSet;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * NeoForge 21.1.238 rejects a creative-tab entry that is already listed.
 * Vanilla already lists every enchantment book, then Apothic lists them again.
 */
@Mixin(BuildCreativeModeTabContentsEvent.class)
public class CreativeTabBooksMixin {
    @Inject(method = "assertNewEntryDoesNotAlreadyExists", at = @At("HEAD"), cancellable = true, remap = false)
    private void apothicpenchanting$keepListedBook(InsertableLinkedOpenCustomHashSet<ItemStack> entries, ItemStack stack, CallbackInfo ci) {
        if (stack.is(Items.ENCHANTED_BOOK) && entries.contains(stack)) {
            ci.cancel();
        }
    }
}
