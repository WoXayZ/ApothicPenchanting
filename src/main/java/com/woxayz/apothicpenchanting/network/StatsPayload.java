package com.woxayz.apothicpenchanting.network;

import com.woxayz.apothicpenchanting.table.SyncedTableStats;
import com.woxayz.apothicpenchanting.table.TableMenuHooks;
import com.woxayz.apothicpenchanting.table.TableStats;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public record StatsPayload(TableStats stats) {
    public static void encode(StatsPayload payload, FriendlyByteBuf buf) {
        TableStats stats = payload.stats;
        buf.writeFloat(stats.eterna());
        buf.writeFloat(stats.quanta());
        buf.writeFloat(stats.arcana());
        buf.writeVarInt(stats.clues());
        buf.writeBoolean(stats.treasure());
        buf.writeBoolean(stats.stable());
        buf.writeVarInt(stats.maxEterna());
        buf.writeBoolean(stats.infusion());
        buf.writeVarInt(stats.lecternBooks());
        buf.writeVarInt(stats.blacklist().size());
        for (ResourceLocation id : stats.blacklist()) buf.writeResourceLocation(id);
    }

    public static StatsPayload decode(FriendlyByteBuf buf) {
        float eterna = buf.readFloat();
        float quanta = buf.readFloat();
        float arcana = buf.readFloat();
        int clues = buf.readVarInt();
        boolean treasure = buf.readBoolean();
        boolean stable = buf.readBoolean();
        int maxEterna = buf.readVarInt();
        boolean infusion = buf.readBoolean();
        int lecternBooks = buf.readVarInt();
        int count = buf.readVarInt();
        Set<ResourceLocation> blacklist = new HashSet<>();
        for (int i = 0; i < count; i++) blacklist.add(buf.readResourceLocation());
        return new StatsPayload(new TableStats(true, eterna, quanta, arcana, clues, treasure, stable, maxEterna, infusion, lecternBooks, Set.copyOf(blacklist)));
    }

    public static void handle(StatsPayload payload, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            SyncedTableStats.set(payload.stats);
            var player = net.minecraft.client.Minecraft.getInstance().player;
            if (player != null && player.containerMenu instanceof TableMenuHooks hooks) {
                hooks.apothicpenchanting$onClientStats();
            }
        });
        context.get().setPacketHandled(true);
    }
}
