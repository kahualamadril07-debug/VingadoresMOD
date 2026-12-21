package com.sentinela.net;

import com.sentinela.SentinelaMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Servidor -> clientes: estado da incursao (para ceu, HUD e efeitos). */
public record IncursionSyncPayload(boolean active, float closeness, int phase) implements CustomPayload {
	public static final Id<IncursionSyncPayload> ID = new Id<>(Identifier.of(SentinelaMod.MOD_ID, "incursion_sync"));
	public static final PacketCodec<RegistryByteBuf, IncursionSyncPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.BOOL, IncursionSyncPayload::active,
			PacketCodecs.FLOAT, IncursionSyncPayload::closeness,
			PacketCodecs.VAR_INT, IncursionSyncPayload::phase,
			IncursionSyncPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
