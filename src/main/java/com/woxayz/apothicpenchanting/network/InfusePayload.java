package com.woxayz.apothicpenchanting.network;

import com.woxayz.apothicpenchanting.ApothicPenchanting;
import com.woxayz.apothicpenchanting.table.TableMenuHooks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import net.neoforged.neoforge.network.handling.IPayloadContext;

public record InfusePayload() implements CustomPacketPayload {
    public static final InfusePayload INSTANCE = new InfusePayload();
    public static final Type<InfusePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ApothicPenchanting.MOD_ID, "infuse"));
    public static final StreamCodec<RegistryFriendlyByteBuf, InfusePayload> CODEC = StreamCodec.unit(INSTANCE);

    public static void handle(InfusePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer && context.player().containerMenu instanceof TableMenuHooks hooks) {
                hooks.apothicpenchanting$infuse();
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
