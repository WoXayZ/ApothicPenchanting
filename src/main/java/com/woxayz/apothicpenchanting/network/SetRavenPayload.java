package com.woxayz.apothicpenchanting.network;

import com.woxayz.apothicpenchanting.ApothicPenchanting;
import com.woxayz.apothicpenchanting.table.TableMenuHooks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetRavenPayload(int eterna, int quanta, int arcana) implements CustomPacketPayload {
    public static final Type<SetRavenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ApothicPenchanting.MOD_ID, "raven"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SetRavenPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.eterna);
                buf.writeVarInt(payload.quanta);
                buf.writeVarInt(payload.arcana);
            },
            buf -> new SetRavenPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt())
    );

    public static void handle(SetRavenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer && context.player().containerMenu instanceof TableMenuHooks hooks) {
                hooks.apothicpenchanting$setRaven(payload.eterna, payload.quanta, payload.arcana);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
