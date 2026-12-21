package com.sentinela.client;

import com.sentinela.net.Payloads;
import com.sentinela.net.TemplateSelectPayload;
import com.sentinela.template.HeroRegistry;
import com.sentinela.template.TemplateHero;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela de seleção de herói — abre quando o jogador cria/entra no mapa pela
 * primeira vez. Mostra as abas (cards) dos 10 heróis do PLANO-PROJETO.md.
 *
 * Escolher um herói salva a seleção e entrega o capacete-herói (identidade
 * visual). Poderes NÃO estão implementados ainda — um herói por vez, sempre
 * com plano aprovado antes. Os ícones dos capacetes são placeholder.
 */
public class TemplateMenuScreen extends Screen {

	/** Quantidade de colunas da grade de heróis. */
	private static final int COLS = 2;

	public TemplateMenuScreen() {
		super(Component.translatable("screen.sentinela.hero_title"));
	}

	@Override
	protected void init() {
		int cx = this.width / 2;

		List<TemplateHero> heroes = new ArrayList<>(HeroRegistry.all().values());

		// Grade de abas: 2 colunas x 5 linhas com os 10 heróis.
		int btnW = 200;
		int btnH = 20;
		int gap = 4;
		int rows = (heroes.size() + COLS - 1) / COLS;
		int gridW = COLS * btnW + (COLS - 1) * gap;
		int gridH = rows * btnH + (rows - 1) * gap;
		int startY = Math.max(28, (this.height - gridH) / 2 - 30);
		int startX = cx - gridW / 2;

		for (int i = 0; i < heroes.size(); i++) {
			TemplateHero hero = heroes.get(i);
			int col = i % COLS;
			int row = i / COLS;
			int x = startX + col * (btnW + gap);
			int y = startY + row * (btnH + gap);

			this.addRenderableWidget(Button.builder(
							Component.translatable(hero.nameKey()),
							btn -> this.choose(hero.id()))
					.bounds(x, y, btnW, btnH)
					.build());
		}

		// Continuar sem herói (nenhuma vantagem, nenhum capacete).
		this.addRenderableWidget(Button.builder(
						Component.translatable("screen.sentinela.template_continue"),
						btn -> this.choose("none"))
				.bounds(cx - 100, startY + gridH + 12, 200, 20)
				.build());

		// Criador de Capacetes: futuro (TODO TEMPLATE), ainda desabilitado.
		this.addRenderableWidget(Button.builder(
						Component.translatable("screen.sentinela.template_crafter_soon"),
						btn -> { /* nada: placeholder desabilitado */ })
				.bounds(cx - 100, startY + gridH + 36, 200, 20)
				.build()
		).active = false;
	}

	/** Escolhe o herói (ou "none"), envia ao servidor e fecha. */
	private void choose(String heroId) {
		Payloads.CHANNEL.sendToServer(new TemplateSelectPayload(heroId));
		this.onClose();
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(g);
		int cx = this.width / 2;

		g.drawCenteredString(this.font, Component.translatable("screen.sentinela.hero_title"),
				cx, 8, 0xFFFFB060);

		// Legenda das categorias + aviso de poderes/ícones em breve.
		g.drawCenteredString(this.font, Component.translatable("screen.sentinela.hero_legend_route"),
				cx, this.height - 44, 0xFFB7B0D4);
		g.drawCenteredString(this.font, Component.translatable("screen.sentinela.hero_legend_support"),
				cx, this.height - 34, 0xFFB7B0D4);
		g.drawCenteredString(this.font, Component.translatable("screen.sentinela.hero_coming"),
				cx, this.height - 22, 0xFF8F86B4);

		super.render(g, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		// Esc fecha sem escolher: o menu volta a abrir no próximo login
		// (o servidor só marca menuDone quando a seleção chega).
		super.onClose();
	}
}
