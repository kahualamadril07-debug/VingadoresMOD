package com.sentinela.template;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * TODO TEMPLATE: dados do jogador para o sistema de capacetes.
 *
 * Salvo no "persistent data" do jogador (sobrevive a morte/respawn e troca de dimensão).
 * Campos:
 *   - menuDone: se o jogador já passou pelo menu inicial (não reabre sozinho);
 *   - helmetId: id do capacete selecionado; "none" = vazio (padrão de hoje).
 */
public final class PlayerHeroData {
	private PlayerHeroData() {}

	private static final String ROOT = "sentinela_template";
	public static final String NO_HELMET = "none";

	private static CompoundTag tag(Player player) {
		CompoundTag root = player.getPersistentData();
		if (!root.contains(ROOT, CompoundTag.TAG_COMPOUND)) {
			root.put(ROOT, new CompoundTag());
		}
		return root.getCompound(ROOT);
	}

	public static boolean isMenuDone(Player player) {
		return tag(player).getBoolean("menuDone");
	}

	public static void setMenuDone(Player player) {
		tag(player).putBoolean("menuDone", true);
	}

	/** Ferramenta de desenvolvedor: faz o menu abrir de novo no próximo login. */
	public static void resetMenu(Player player) {
		tag(player).putBoolean("menuDone", false);
	}

	public static String getHelmetId(Player player) {
		String id = tag(player).getString("helmetId");
		return id.isEmpty() ? NO_HELMET : id;
	}

	public static void setHelmetId(Player player, String id) {
		tag(player).putString("helmetId", (id == null || id.isEmpty()) ? NO_HELMET : id);
	}

	/** Copia os dados do jogador antigo para o novo no respawn (PlayerEvent.Clone). */
	public static void copyOnClone(Player oldPlayer, Player newPlayer) {
		if (oldPlayer.getPersistentData().contains(ROOT, CompoundTag.TAG_COMPOUND)) {
			newPlayer.getPersistentData().put(ROOT, oldPlayer.getPersistentData().getCompound(ROOT).copy());
		}
	}
}
