package com.sentinela.client;

import net.minecraft.client.Minecraft;

/**
 * TODO TEMPLATE: estado do cliente para o sistema de capacetes.
 * Só guarda flags — quem decide abrir a tela é o tick abaixo.
 */
public final class TemplateClient {
	private TemplateClient() {}

	/** O servidor pediu para abrir o menu (abre no próximo tick em que der). */
	public static volatile boolean pendingMenu;

	// TODO TEMPLATE: sincronizados pelo TemplateStatePayload; a tela futura de herói vai ler isto.
	public static volatile boolean menuDone;
	public static volatile String helmetId = "none";

	/**
	 * Chamado todo tick do cliente (depois dos null-checks de player/level).
	 * Abre o menu uma única vez, quando não há outra tela na frente.
	 */
	static void tick(Minecraft client) {
		if (!pendingMenu) {
			return;
		}
		if (client.player == null || client.level == null || client.screen != null) {
			return;
		}
		pendingMenu = false;
		client.setScreen(new TemplateMenuScreen());
	}
}
