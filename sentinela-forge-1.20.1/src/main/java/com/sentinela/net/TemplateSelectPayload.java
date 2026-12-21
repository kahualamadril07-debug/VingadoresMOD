package com.sentinela.net;

import com.sentinela.template.HeroRegistry;
import com.sentinela.template.PlayerHeroData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * TODO TEMPLATE: cliente -> servidor, confirma a seleção do menu.
 *
 * O servidor valida SEMPRE: hoje só o valor "none" (sem herói) é aceito, porque o
 * registro de heróis está vazio. Qualquer id desconhecido é rejeitado com uma
 * mensagem — nunca causa crash.
 */
public record TemplateSelectPayload(String helmetId) {
	public static void encode(TemplateSelectPayload msg, FriendlyByteBuf buf) {
		buf.writeUtf(msg.helmetId == null ? "" : msg.helmetId, 64);
	}

	public static TemplateSelectPayload decode(FriendlyByteBuf buf) {
		return new TemplateSelectPayload(buf.readUtf(64));
	}

	public static void handle(TemplateSelectPayload msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer sender = ctx.get().getSender();
			if (sender == null) {
				return;
			}
			String id = msg.helmetId() == null ? "" : msg.helmetId().trim();
			boolean valid = id.isEmpty() || PlayerHeroData.NO_HELMET.equals(id) || HeroRegistry.isRegistered(id);
			if (!valid) {
				// TODO TEMPLATE: seleção desconhecida é rejeitada em silêncio (sem crash).
				sender.displayClientMessage(Component.translatable("msg.sentinela.template_invalid_selection"), true);
				return;
			}
			PlayerHeroData.setHelmetId(sender, id.isEmpty() ? PlayerHeroData.NO_HELMET : id);
			PlayerHeroData.setMenuDone(sender);
			Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
					new TemplateStatePayload(true, PlayerHeroData.getHelmetId(sender)));
		});
		ctx.get().setPacketHandled(true);
	}
}
