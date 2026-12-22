package com.sentinela.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** HUD: barra de energia, distancia da Terra 2, aviso de impacto, Modo Total e tinta vermelha na tela. */
public final class HudRenderer {
	private HudRenderer() {}

	public static void render(GuiGraphics ctx, float partialTick) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui) {
			return;
		}
		int w = ctx.guiWidth();
		int h = ctx.guiHeight();
		float c = ClientState.display;

		// tinta vermelho/laranja que cresce com a proximidade
		if (c > 0.05f) {
			int alpha = (int) (Mth.clamp(c * c, 0.0f, 1.0f) * 70.0f);
			ctx.fill(0, 0, w, h, (alpha << 24) | 0xE04010);
			int edge = (int) (Mth.clamp(c, 0.0f, 1.0f) * 110.0f);
			ctx.fillGradient(0, 0, w, h / 4, (edge << 24) | 0xFF3000, 0x00FF3000);
			ctx.fillGradient(0, h - h / 4, w, h, 0x00FF3000, (edge << 24) | 0xFF3000);
		}

		// segurando a Terra 2: nevoa dourada e bordas azul-esverdeadas
		float hold = ClientState.holdFade;
		if (hold > 0.02f) {
			ctx.fill(0, 0, w, h, (((int) (hold * 26.0f)) << 24) | 0xFFE0A0);
			int edge = (int) (hold * 95.0f);
			ctx.fillGradient(0, 0, w, h / 3, (edge << 24) | 0x20F0D0, 0x0020F0D0);
			ctx.fillGradient(0, h - h / 3, w, h, 0x0020F0D0, (edge << 24) | 0x20F0D0);
		}

		drawEnergy(ctx, mc, h);
		if (ClientState.active) {
			drawTerra2(ctx, mc, w);
		}
	}

	private static void drawEnergy(GuiGraphics ctx, Minecraft mc, int h) {
		AbilityHud.render(ctx, mc);
		// FLASH branco do pop-up da Terra 2 (nave saindo do hiperespaco)
		float cFlash = ClientState.display;
		if (cFlash > 0.13f && cFlash < 0.45f) {
			float flash = net.minecraft.util.Mth.clamp(1.0f - (cFlash - 0.13f) * 6.0f, 0.0f, 1.0f);
			if (flash > 0.01f) {
				int col = ((int) (flash * 160) << 24) | 0xFFFFFF;
				ctx.fill(0, 0, ctx.guiWidth(), ctx.guiHeight(), col);
			}
		}
		// A barra de energia é do SENTINELA: some quando outro herói está equipado.
		if (mc.player != null && mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD)
				.getItem() instanceof com.sentinela.template.TemplateHelmetItem helmet
				&& helmet.heroId() != null && !"sentinela".equals(helmet.heroId())) {
			return;
		}
		int x = 10;
		int y = h - 30;
		int barW = 100;
		float pct = Mth.clamp(ClientState.energy / 100.0f, 0.0f, 1.0f);
		boolean total = ClientState.totalTicks > 0;

		ctx.drawString(mc.font, Component.translatable(total ? "hud.sentinela.total" : "hud.sentinela.energy"),
				x, y - 11, total ? 0xFFFFD040 : 0xFFE0C060, true);
		ctx.fill(x - 1, y - 1, x + barW + 1, y + 7, 0xFF000000);
		ctx.fill(x, y, x + barW, y + 6, 0xFF3A2A08);

		int color = total ? 0xFFFFF0A0 : (pct < 0.25f ? 0xFFFF5020 : 0xFFFFC020);
		if (total) {
			float remaining = ClientState.totalTicks / 600.0f;
			ctx.fill(x, y, x + (int) (barW * Mth.clamp(remaining, 0.0f, 1.0f)), y + 6, color);
		} else {
			ctx.fill(x, y, x + (int) (barW * pct), y + 6, color);
		}
	}

	private static void drawTerra2(GuiGraphics ctx, Minecraft mc, int w) {
		int barW = 160;
		int x = (w - barW) / 2;
		int y = 22;
		float c = Mth.clamp(ClientState.closeness, 0.0f, 1.0f);

		ctx.drawCenteredString(mc.font, Component.translatable("hud.sentinela.terra2"), w / 2, y - 12, 0xFFFFB060);
		ctx.fill(x - 1, y - 1, x + barW + 1, y + 7, 0xFF000000);
		ctx.fill(x, y, x + barW, y + 6, 0xFF201008);

		// verde -> amarelo -> vermelho
		int r = (int) (Mth.clamp(c * 2.0f, 0.0f, 1.0f) * 255.0f);
		int g = (int) (Mth.clamp((1.0f - c) * 2.0f, 0.0f, 1.0f) * 255.0f);
		int color = 0xFF000000 | (r << 16) | (g << 8) | 0x20;
		ctx.fill(x, y, x + (int) (barW * c), y + 6, color);

		if (c > 0.85f && (ClientState.time / 6) % 2 == 0) {
			ctx.drawCenteredString(mc.font, Component.translatable("hud.sentinela.impact_warning"), w / 2, y + 14, 0xFFFF3030);
		}
	}
}
