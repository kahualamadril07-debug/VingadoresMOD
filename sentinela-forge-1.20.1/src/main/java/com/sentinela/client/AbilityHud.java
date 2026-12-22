package com.sentinela.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * HUD de habilidades estilo mods de heroi (referencia: HudElementAbility/Alerts
 * do FiskHeroes): fila de icones com tecla + barra de recarga, barra de carga do
 * raio, alertas flutuantes e indicador de velocidade.
 */
public final class AbilityHud {
	private AbilityHud() {}

	private static final Map<Character, Integer> CD = new HashMap<>();   // restante em frames
	private static final Map<Character, Integer> CD_MAX = new HashMap<>();
	private static final List<String> ALERTS = new ArrayList<>();
	private static final List<Integer> ALERT_T = new ArrayList<>();
	private static long lastAlertMs;
	private static boolean wasCasting;

	public static boolean punchHeld;
	public static int punchCharge;
	private static int flashT;

	public static void flash(int frames) {
		flashT = Math.max(flashT, frames);
	}

	public static void trigger(char key, int seconds) {
		CD.put(key, seconds * 20);
		CD_MAX.put(key, seconds * 20);
	}

	public static void alert(String text) {
		long now = System.currentTimeMillis();
		if (now - lastAlertMs < 2500 || ALERTS.contains(text)) {
			return;
		}
		while (ALERTS.size() >= 2) {
			ALERTS.remove(0);
			ALERT_T.remove(0);
		}
		lastAlertMs = now;
		ALERTS.add(text);
		ALERT_T.add(80);
	}

	public static void render(GuiGraphics ctx, Minecraft mc) {
		// tick
		for (Character k : CD.keySet()) {
			CD.merge(k, -1, Integer::sum);
		}
		CD.entrySet().removeIf(e -> e.getValue() <= 0);
		Iterator<String> ai = ALERTS.iterator();
		Iterator<Integer> ti = ALERT_T.iterator();
		while (ti.hasNext()) {
			ti.next();
			ti.remove();
			ai.next();
			ai.remove();
		}

		int w = ctx.guiWidth(), h = ctx.guiHeight();
		if (flashT > 0) {
			ctx.fill(0, 0, w, h, ((int) (flashT / 8.0f * 80) << 24) | 0xFFF4D890);
			flashT--;
		}
		// fila de icones: X R F C B H
		char[] keys = {'X', 'R', 'F', 'C', 'B', 'H', 'N', 'Z'};
		int size = 14, gap = 3;
		int total = keys.length * (size + gap) - gap;
		int x0 = w / 2 - total / 2, y0 = h - 52;
		for (char k : keys) {
			boolean onCd = CD.containsKey(k);
			int col = onCd ? 0x66404040 : 0x9920242C;
			ctx.fill(x0, y0, x0 + size, y0 + size, col);
			ctx.fill(x0, y0, x0 + size, y0 + 1, 0xFFE8B84B);
			ctx.drawCenteredString(mc.font, String.valueOf(k), x0 + size / 2, y0 + 4, onCd ? 0x88FFFFFF : 0xFFFFD87A);
			if (onCd) {
				int cd = CD.get(k), max = Math.max(1, CD_MAX.get(k));
				int fill = (int) (size * (1.0 - (double) cd / max));
				ctx.fill(x0, y0 + size - fill, x0 + size, y0 + size, 0x66000000);
				ctx.drawCenteredString(mc.font, String.valueOf(Math.max(1, (cd + 19) / 20)), x0 + size / 2, y0 + 4, 0xFFBBBBBB);
			}
			x0 += size + gap;
		}
		// barra de carga do raio (X segurando)
		if (BeamRenderer.localCasting) {
			float charge = BeamRenderer.charge();
			int bw = total;
			ctx.fill(w / 2 - bw / 2, y0 - 6, w / 2 - bw / 2 + (int) (bw * charge), y0 - 3, 0xFFE8B84B);
			if (!wasCasting) {
				alert(Component.translatable("msg.sentinela.raio_ativo").getString());
			}
		}
		wasCasting = BeamRenderer.localCasting;
		if (punchHeld && punchCharge > 4) {
			float c2 = Math.min(1.0f, punchCharge / 60.0f);
			int bw2 = total;
			ctx.fill(w / 2 - bw2 / 2, y0 - 6, w / 2 - bw2 / 2 + (int) (bw2 * c2), y0 - 3, 0xFFFF6030);
		}
		// alertas flutuantes
		int ay = h / 2 - 90;
		for (String s : ALERTS) {
			ctx.drawCenteredString(mc.font, s, w / 2, ay, 0xFFFFD87A);
			ay += 12;
		}
		// velocidade
		if (mc.player != null) {
			double v = mc.player.getDeltaMovement().horizontalDistance() * 20.0;
			ctx.drawString(mc.font, String.format("%.0f b/s", v), w - 42, 4, 0x999FD8FF);
		}
		// alerta de energia baixa
		if (ClientState.energy < 20f) {
			alert(Component.translatable("msg.sentinela.energia_baixa").getString());
		}
	}
}
