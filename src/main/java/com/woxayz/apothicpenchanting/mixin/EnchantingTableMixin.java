package com.woxayz.apothicpenchanting.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.shadowsoffire.apothic_enchanting.table.ApothEnchantingTableBlock;
import dev.shadowsoffire.apothic_enchanting.table.RavenEnchantingTableBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Nameable;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import archives.tater.penchant.menu.PenchantmentMenu;
import archives.tater.penchant.registry.PenchantFlag;

@Mixin({ApothEnchantingTableBlock.class, RavenEnchantingTableBlock.class})
public class EnchantingTableMixin {
    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void apothicpenchanting$openPenchant(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (!PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        if (level.isClientSide()) {
            cir.setReturnValue(InteractionResult.SUCCESS);
            return;
        }
        Component title = level.getBlockEntity(pos) instanceof Nameable nameable
                ? nameable.getDisplayName()
                : Component.translatable("container.enchant");
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, opener) -> new PenchantmentMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                title));
        if (player.containerMenu instanceof PenchantmentMenu menu) menu.sendEnchantments();
        cir.setReturnValue(InteractionResult.CONSUME);
    }
}
