package com.woxayz.apothicpenchanting.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenFields {
    @Accessor("imageWidth")
    int apothicpenchanting$imageWidth();

    @Accessor("imageHeight")
    int apothicpenchanting$imageHeight();

    @Accessor("imageHeight")
    void apothicpenchanting$imageHeight(int height);

    @Accessor("inventoryLabelY")
    void apothicpenchanting$inventoryLabelY(int y);

    @Accessor("leftPos")
    int apothicpenchanting$leftPos();

    @Accessor("topPos")
    int apothicpenchanting$topPos();
}
