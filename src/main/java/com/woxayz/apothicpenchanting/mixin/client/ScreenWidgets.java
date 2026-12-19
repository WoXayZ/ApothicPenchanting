package com.woxayz.apothicpenchanting.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;

@Mixin(Screen.class)
public interface ScreenWidgets {
    @Accessor("renderables")
    List<Renderable> apothicpenchanting$renderables();

    @Accessor("children")
    List<GuiEventListener> apothicpenchanting$children();

    @Accessor("narratables")
    List<NarratableEntry> apothicpenchanting$narratables();
}
