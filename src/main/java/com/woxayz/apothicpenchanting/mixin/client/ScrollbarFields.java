package com.woxayz.apothicpenchanting.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import archives.tater.penchant.client.gui.ScrollbarComponent;

@Mixin(value = ScrollbarComponent.class, remap = false)
public interface ScrollbarFields {
    @Accessor("y")
    int apothicpenchanting$y();

    @Accessor("y")
    void apothicpenchanting$y(int y);

    @Accessor("regionY")
    int apothicpenchanting$regionY();

    @Accessor("regionY")
    void apothicpenchanting$regionY(int y);
}
