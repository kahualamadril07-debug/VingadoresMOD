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
				// Seleção desconhecida é rejeitada em silêncio (sem crash).
				sender.displayClientMessage(Component.translatable("msg.sentinela.template_invalid_selection"), true);
				return;
			}
			String chosen = id.isEmpty() ? PlayerHeroData.NO_HELMET : id;
			PlayerHeroData.setHelmetId(sender, chosen);
			PlayerHeroData.setMenuDone(sender);
			giveHeroHelmet(sender, chosen);
			Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
					new TemplateStatePayload(true, PlayerHeroData.getHelmetId(sender)));
		});
		ctx.get().setPacketHandled(true);
	}

	/**
	 * Entrega o capacete do herói escolhido (um só por jogador: tira os antigos).
	 * "none" apenas remove os capacetes — nenhuma vantagem é dada.
	 */
	private static void giveHeroHelmet(ServerPlayer player, String heroId) {
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(slot);
			if (!stack.isEmpty() && (stack.getItem() instanceof com.sentinela.template.TemplateHelmetItem
					|| stack.is(com.sentinela.registry.ModItems.PISTOLA.get())
					|| stack.is(com.sentinela.registry.ModItems.KATANAS.get()))) {
				player.getInventory().setItem(slot, net.minecraft.world.item.ItemStack.EMPTY);
			}
		}
		if (HeroRegistry.isRegistered(heroId)) {
			net.minecraft.world.item.Item helmet = com.sentinela.registry.ModItems.heroHelmet(heroId);
			if (helmet != null) {
				player.getInventory().add(new net.minecraft.world.item.ItemStack(helmet));
			}
			// Deadpool entra em campo com as duas pistolas (modelo 3D nas mãos).
			if ("deadpool".equals(heroId)) {
				player.getInventory().add(new net.minecraft.world.item.ItemStack(
						com.sentinela.registry.ModItems.PISTOLA.get(), 2));
				player.getInventory().add(new net.minecraft.world.item.ItemStack(
						com.sentinela.registry.ModItems.KATANAS.get(), 2));
			}
		}
	}
}
