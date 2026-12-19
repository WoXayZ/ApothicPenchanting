package com.woxayz.apothicpenchanting.network;

import com.woxayz.apothicpenchanting.table.TableMenuHooks;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record InfusePayload() {
    public static final InfusePayload INSTANCE = new InfusePayload();

    public static void encode(InfusePayload payload, FriendlyByteBuf buf) {}

    public static InfusePayload decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }

    public static void handle(InfusePayload payload, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null && player.containerMenu instanceof TableMenuHooks hooks) {
                hooks.apothicpenchanting$infuse();
            }
        });
        context.get().setPacketHandled(true);
    }
}
