package com.sentinela.net;

import com.sentinela.SentinelaMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Servidor -> jogador: energia e estado dos poderes dele (para o HUD e os aneis). */
public record PowerSyncPayload(float energy, boolean flight, int totalTicks, boolean holding) implements CustomPayload {
	public static final Id<PowerSyncPayload> ID = new Id<>(Identifier.of(SentinelaMod.MOD_ID, "power_sync"));
	public static final PacketCodec<RegistryByteBuf, PowerSyncPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.FLOAT, PowerSyncPayload::energy,
			PacketCodecs.BOOL, PowerSyncPayload::flight,
			PacketCodecs.VAR_INT, PowerSyncPayload::totalTicks,
			PacketCodecs.BOOL, PowerSyncPayload::holding,
			PowerSyncPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
