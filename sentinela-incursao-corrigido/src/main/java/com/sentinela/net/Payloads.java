package com.sentinela.net;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class Payloads {
	private Payloads() {}

	public static void register() {
		PayloadTypeRegistry.playC2S().register(ActionPayload.ID, ActionPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(IncursionSyncPayload.ID, IncursionSyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(PowerSyncPayload.ID, PowerSyncPayload.CODEC);
	}
}
