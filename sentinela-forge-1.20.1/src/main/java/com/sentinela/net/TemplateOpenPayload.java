package com.sentinela.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * TODO TEMPLATE: servidor -> cliente, pede para abrir o menu de seleção (só quando
 * o jogador ainda não escolheu). O cliente apenas marca uma flag e abre a tela
 * no próximo tick (evita abrir por cima das telas de carregamento).
 */
public record TemplateOpenPayload() {
	public static void encode(TemplateOpenPayload msg, FriendlyByteBuf buf) {
	}

	public static TemplateOpenPayload decode(FriendlyByteBuf buf) {
		return new TemplateOpenPayload();
	}

	public static void handle(TemplateOpenPayload msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			if (ctx.get().getDirection().getReceptionSide().isClient()) {
				com.sentinela.client.TemplateClient.pendingMenu = true;
			}
		});
		ctx.get().setPacketHandled(true);
	}
}
