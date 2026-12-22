package com.sentinela.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: o jogador apertou (ou soltou) uma tecla de poder. */
public record ActionPayload(int action) {
	public static final int FLIGHT = 0;
	public static final int RETURN_MISSILE = 1;
	public static final int TOTAL_MODE = 2;
	public static final int HOLD_START = 3;
	public static final int HOLD_STOP = 4;
	public static final int ENERGY_BLAST = 5;
	public static final int FORCE_FIELD = 6;
	public static final int NOVA_DASH = 7;
	public static final int RAIO_START = 8;
	public static final int RAIO_STOP = 9;
	public static final int SPEED_TOGGLE = 10;
	public static final int PUNCH_START = 11;
	public static final int PUNCH_STOP = 12;

	public static void encode(ActionPayload msg, FriendlyByteBuf buf) {
		buf.writeVarInt(msg.action);
	}

	public static ActionPayload decode(FriendlyByteBuf buf) {
		return new ActionPayload(buf.readVarInt());
	}

	public static void handle(ActionPayload msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer sender = ctx.get().getSender();
			if (sender != null) {
				com.sentinela.power.PowerManager.handleAction(sender, msg.action());
			}
		});
		ctx.get().setPacketHandled(true);
	}
}
