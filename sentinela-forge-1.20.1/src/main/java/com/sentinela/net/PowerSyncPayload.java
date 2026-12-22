package com.sentinela.net;

import com.sentinela.client.ClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> jogador: energia e estado dos poderes dele (para o HUD e os aneis). */
public record PowerSyncPayload(float energy, boolean flight, int totalTicks, boolean holding,
							   boolean speed, int shieldTicks) {
	public static void encode(PowerSyncPayload msg, FriendlyByteBuf buf) {
		buf.writeFloat(msg.energy);
		buf.writeBoolean(msg.flight);
		buf.writeVarInt(msg.totalTicks);
		buf.writeBoolean(msg.holding);
		buf.writeBoolean(msg.speed);
		buf.writeVarInt(msg.shieldTicks);
	}

	public static PowerSyncPayload decode(FriendlyByteBuf buf) {
		return new PowerSyncPayload(buf.readFloat(), buf.readBoolean(), buf.readVarInt(),
				buf.readBoolean(), buf.readBoolean(), buf.readVarInt());
	}

	public static void handle(PowerSyncPayload msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			if (ctx.get().getDirection().getReceptionSide().isClient()) {
				ClientState.energy = msg.energy();
				ClientState.flight = msg.flight();
				ClientState.totalTicks = msg.totalTicks();
				ClientState.holding = msg.holding();
				ClientState.speed = msg.speed();
				ClientState.shieldTicks = msg.shieldTicks();
			}
		});
		ctx.get().setPacketHandled(true);
	}
}
