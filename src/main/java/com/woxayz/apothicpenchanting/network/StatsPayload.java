package com.woxayz.apothicpenchanting.network;

import com.woxayz.apothicpenchanting.ApothicPenchanting;
import com.woxayz.apothicpenchanting.table.SyncedTableStats;
import com.woxayz.apothicpenchanting.table.TableMenuHooks;
import com.woxayz.apothicpenchanting.table.TableStats;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashSet;
import java.util.Set;

public record StatsPayload(TableStats stats) implements CustomPacketPayload {
    public static final Type<StatsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ApothicPenchanting.MOD_ID, "stats"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StatsPayload> CODEC = StreamCodec.of(StatsPayload::write, StatsPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, StatsPayload payload) {
        TableStats stats = payload.stats;
        buf.writeFloat(stats.eterna());
        buf.writeFloat(stats.quanta());
        buf.writeFloat(stats.arcana());
        buf.writeVarInt(stats.clues());
        buf.writeBoolean(stats.treasure());
        buf.writeBoolean(stats.stable());
        buf.writeBoolean(stats.raven());
        buf.writeVarInt(stats.maxEterna());
        buf.writeBoolean(stats.infusion());
        buf.writeVarInt(stats.lecternBooks());
        buf.writeVarInt(stats.blacklist().size());
        for (ResourceLocation id : stats.blacklist()) buf.writeResourceLocation(id);
    }

    private static StatsPayload read(RegistryFriendlyByteBuf buf) {
        float eterna = buf.readFloat();
        float quanta = buf.readFloat();
        float arcana = buf.readFloat();
        int clues = buf.readVarInt();
        boolean treasure = buf.readBoolean();
        boolean stable = buf.readBoolean();
        boolean raven = buf.readBoolean();
        int maxEterna = buf.readVarInt();
        boolean infusion = buf.readBoolean();
        int lecternBooks = buf.readVarInt();
        int count = buf.readVarInt();
        Set<ResourceLocation> blacklist = new HashSet<>();
        for (int i = 0; i < count; i++) blacklist.add(buf.readResourceLocation());
        return new StatsPayload(new TableStats(true, eterna, quanta, arcana, clues, treasure, stable, raven, maxEterna, infusion, lecternBooks, Set.copyOf(blacklist)));
    }

    public static void handle(StatsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            SyncedTableStats.set(payload.stats);
            if (context.player().containerMenu instanceof TableMenuHooks hooks) {
                hooks.apothicpenchanting$onClientStats();
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
