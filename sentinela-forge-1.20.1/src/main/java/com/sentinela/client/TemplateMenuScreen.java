package com.sentinela.client;

import com.sentinela.net.Payloads;
import com.sentinela.net.TemplateSelectPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * TODO TEMPLATE: tela de seleção de herói (MENU TEMPLATE).
 *
 * Esta tela mostra APENAS um card placeholder. Não existe nenhum herói, nem
 * seleção jogável, nem poderes. O único botão real confirma "continuar sem herói".
 *
 * REGRA: NÃO adicionar heróis nesta tela. Quando heróis existirem no futuro,
 * eles apareceriam como cards aqui (ver TODO TEMPLATE abaixo).
 */
public class TemplateMenuScreen extends Screen {

	public TemplateMenuScreen() {
		super(Component.translatable("screen.sentinela.template_menu_title"));
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int cy = this.height / 2;

		// Botão principal: continuar sem herói (única escolha possível hoje).
		this.addRenderableWidget(Button.builder(
						Component.translatable("screen.sentinela.template_continue"),
						btn -> {
							// Confirma "nenhum herói" e fecha. O servidor salva e não reabre mais.
							Payloads.CHANNEL.sendToServer(new TemplateSelectPayload("none"));
							this.onClose();
						})
				.bounds(cx - 100, cy + 40, 200, 20)
				.build());

		// TODO TEMPLATE: botão DESABILITADO do futuro "Criador de Capacetes".
		// Sem receita, sem item novo, sem cópia/cor/símbolo — só o placeholder.
		this.addRenderableWidget(Button.builder(
						Component.translatable("screen.sentinela.template_crafter_soon"),
						btn -> { /* nada: placeholder desabilitado */ })
				.bounds(cx - 100, cy + 68, 200, 20)
				.build()
		).active = false;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(g);
		int cx = this.width / 2;
		int cy = this.height / 2;

		// Card placeholder do slot de herói.
		int cardW = 220;
		int cardH = 90;
		int x0 = cx - cardW / 2;
		int y0 = cy - 70;
		g.fill(x0 - 2, y0 - 2, x0 + cardW + 2, y0 + cardH + 2, 0xFF000000);
		g.fill(x0, y0, x0 + cardW, y0 + cardH, 0xFF1B1730);
		g.drawCenteredString(this.font, Component.translatable("screen.sentinela.template_slot"),
				cx, y0 + 18, 0xFFFFB060);
		g.drawCenteredString(this.font, Component.translatable("screen.sentinela.template_no_heroes"),
				cx, y0 + 48, 0xFFB7B0D4);

		// TODO TEMPLATE: no futuro, os cards de heróis registrados em HeroRegistry
		// apareceriam aqui. NENHUM herói foi criado — apenas o template.

		super.render(g, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		// Esc fecha sem confirmar: o menu volta a abrir no próximo login
		// (o servidor só marca menuDone quando a seleção chega).
		super.onClose();
	}
}
