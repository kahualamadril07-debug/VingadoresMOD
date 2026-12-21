package com.sentinela.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * TODO TEMPLATE: servidor -> cliente, sincroniza o estado do template do jogador
 * (menuDone + capacete selecionado). Hoje o cliente só guarda os valores; no
 * futuro a tela/overlay de herói vai ler isto.
 */
public record TemplateStatePayload(boolean menuDone, String helmetId) {
	public static void encode(TemplateStatePayload msg, FriendlyByteBuf buf) {
		buf.writeBoolean(msg.menuDone);
		buf.writeUtf(msg.helmetId == null ? "none" : msg.helmetId, 64);
	}

	public static TemplateStatePayload decode(FriendlyByteBuf buf) {
		return new TemplateStatePayload(buf.readBoolean(), buf.readUtf(64));
	}

	public static void handle(TemplateStatePayload msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			if (ctx.get().getDirection().getReceptionSide().isClient()) {
				com.sentinela.client.TemplateClient.menuDone = msg.menuDone();
				com.sentinela.client.TemplateClient.helmetId = msg.helmetId();
			}
		});
		ctx.get().setPacketHandled(true);
	}
}
