package com.sentinela.net;

import com.sentinela.client.ClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> clientes: estado da incursao (para ceu, HUD e efeitos). */
public record IncursionSyncPayload(boolean active, float closeness, int phase) {
	public static void encode(IncursionSyncPayload msg, FriendlyByteBuf buf) {
		buf.writeBoolean(msg.active);
		buf.writeFloat(msg.closeness);
		buf.writeVarInt(msg.phase);
	}

	public static IncursionSyncPayload decode(FriendlyByteBuf buf) {
		return new IncursionSyncPayload(buf.readBoolean(), buf.readFloat(), buf.readVarInt());
	}

	public static void handle(IncursionSyncPayload msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			// So existe ClientState no cliente; o lado dedicado nunca executa este bloco.
			if (ctx.get().getDirection().getReceptionSide().isClient()) {
				ClientState.active = msg.active();
				ClientState.closeness = msg.closeness();
				ClientState.phase = msg.phase();
			}
		});
		ctx.get().setPacketHandled(true);
	}
}
