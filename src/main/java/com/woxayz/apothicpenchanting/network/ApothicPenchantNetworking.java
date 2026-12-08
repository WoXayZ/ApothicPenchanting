package com.woxayz.apothicpenchanting.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ApothicPenchantNetworking {
    private ApothicPenchantNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(StatsPayload.TYPE, StatsPayload.CODEC, StatsPayload::handle);
        registrar.playToServer(InfusePayload.TYPE, InfusePayload.CODEC, InfusePayload::handle);
        registrar.playToServer(RequestStatsPayload.TYPE, RequestStatsPayload.CODEC, RequestStatsPayload::handle);
        registrar.playToServer(SetRavenPayload.TYPE, SetRavenPayload.CODEC, SetRavenPayload::handle);
    }
}
