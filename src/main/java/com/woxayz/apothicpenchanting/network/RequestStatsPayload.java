package com.woxayz.apothicpenchanting.network;

import com.woxayz.apothicpenchanting.table.TableMenuHooks;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The enchant screen asks again after another screen, such as JEI, cleared the client copy. */
public record RequestStatsPayload() {
    public static final RequestStatsPayload INSTANCE = new RequestStatsPayload();

    public static void encode(RequestStatsPayload payload, FriendlyByteBuf buf) {}

    public static RequestStatsPayload decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }

    public static void handle(RequestStatsPayload payload, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null && player.containerMenu instanceof TableMenuHooks hooks) {
                hooks.apothicpenchanting$republish();
            }
        });
        context.get().setPacketHandled(true);
    }
}
