package com.sentinela.net;

import com.sentinela.SentinelaMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Canal de rede do mod (Forge SimpleChannel no lugar dos CustomPayload do Fabric). */
public final class Payloads {
	private Payloads() {}

	private static final String PROTOCOL_VERSION = "1";

	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(SentinelaMod.MOD_ID, "main"),
			() -> PROTOCOL_VERSION,
			PROTOCOL_VERSION::equals,
			PROTOCOL_VERSION::equals);

	public static void register() {
		CHANNEL.registerMessage(0, ActionPayload.class,
				ActionPayload::encode, ActionPayload::decode, ActionPayload::handle);
		CHANNEL.registerMessage(1, IncursionSyncPayload.class,
				IncursionSyncPayload::encode, IncursionSyncPayload::decode, IncursionSyncPayload::handle);
		CHANNEL.registerMessage(2, PowerSyncPayload.class,
				PowerSyncPayload::encode, PowerSyncPayload::decode, PowerSyncPayload::handle);
		// TODO TEMPLATE: pacotes do sistema de capacetes (menu/estado/selecao).
		CHANNEL.registerMessage(3, TemplateOpenPayload.class,
				TemplateOpenPayload::encode, TemplateOpenPayload::decode, TemplateOpenPayload::handle);
		CHANNEL.registerMessage(4, TemplateSelectPayload.class,
				TemplateSelectPayload::encode, TemplateSelectPayload::decode, TemplateSelectPayload::handle);
		CHANNEL.registerMessage(5, TemplateStatePayload.class,
				TemplateStatePayload::encode, TemplateStatePayload::decode, TemplateStatePayload::handle);
	}
}
