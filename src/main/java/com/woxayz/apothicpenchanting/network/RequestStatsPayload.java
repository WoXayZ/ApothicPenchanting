package com.woxayz.apothicpenchanting.network;

import com.woxayz.apothicpenchanting.ApothicPenchanting;
import com.woxayz.apothicpenchanting.table.TableMenuHooks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The enchant screen asks again after another screen, such as JEI, cleared the client copy. */
public record RequestStatsPayload() implements CustomPacketPayload {
    public static final RequestStatsPayload INSTANCE = new RequestStatsPayload();
    public static final Type<RequestStatsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ApothicPenchanting.MOD_ID, "request_stats"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestStatsPayload> CODEC = StreamCodec.unit(INSTANCE);

    public static void handle(RequestStatsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer && context.player().containerMenu instanceof TableMenuHooks hooks) {
                hooks.apothicpenchanting$republish();
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
