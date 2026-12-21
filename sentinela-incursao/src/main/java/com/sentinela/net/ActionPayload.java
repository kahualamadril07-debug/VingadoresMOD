package com.sentinela.net;

import com.sentinela.SentinelaMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Cliente -> servidor: o jogador apertou (ou soltou) uma tecla de poder. */
public record ActionPayload(int action) implements CustomPayload {
	public static final int FLIGHT = 0;
	public static final int RETURN_MISSILE = 1;
	public static final int TOTAL_MODE = 2;
	public static final int HOLD_START = 3;
	public static final int HOLD_STOP = 4;
	public static final int ENERGY_BLAST = 5;
	public static final int FORCE_FIELD = 6;
	public static final int NOVA_DASH = 7;

	public static final Id<ActionPayload> ID = new Id<>(Identifier.of(SentinelaMod.MOD_ID, "action"));
	public static final PacketCodec<ByteBuf, ActionPayload> CODEC =
			PacketCodecs.VAR_INT.xmap(ActionPayload::new, ActionPayload::action);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
