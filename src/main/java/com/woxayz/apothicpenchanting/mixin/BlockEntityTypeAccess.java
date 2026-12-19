package com.woxayz.apothicpenchanting.mixin;

import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

@Mixin(BlockEntityType.class)
public interface BlockEntityTypeAccess {
    @Accessor("validBlocks")
    @Mutable
    Set<Block> apothicpenchanting$validBlocks();

    @Accessor("validBlocks")
    @Mutable
    void apothicpenchanting$validBlocks(Set<Block> blocks);
}
