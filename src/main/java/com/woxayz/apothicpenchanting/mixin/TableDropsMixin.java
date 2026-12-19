package com.woxayz.apothicpenchanting.mixin;

import com.woxayz.apothicpenchanting.table.StoredBooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.shadowsoffire.apotheosis.ench.table.ApothEnchantBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ApothEnchantBlock.class)
public class TableDropsMixin {
    @Inject(method = "onRemove", at = @At("HEAD"))
    private void apothicpenchanting$dropBooks(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston, CallbackInfo ci) {
        if (level.isClientSide || state.is(newState.getBlock())) return;
        if (!(level.getBlockEntity(pos) instanceof EnchantmentTableBlockEntity table)) return;
        ItemStack books = StoredBooks.remove(table);
        if (!books.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), books);
    }
}
