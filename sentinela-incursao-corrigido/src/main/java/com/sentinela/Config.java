package com.sentinela;

import net.minecraft.util.math.Vec3d;

/**
 * Constantes de balanceamento. Mexa aqui para ajustar a dificuldade.
 * (1 segundo = 20 ticks)
 */
public final class Config {
	private Config() {}

	// --- Incursao ---
	/** Quanto tempo a Terra 2 leva para chegar sozinha, sem ninguem segurando (ticks). */
	public static final int DURATION_TICKS = 20 * 60 * 6; // 6 minutos
	/** Proximidade inicial (0 = longe, 1 = impacto). */
	public static final float START_CLOSENESS = 0.20f;
	/** Se a proximidade cair abaixo disso, a Terra 2 recua e voce vence. */
	public static final float VICTORY_CLOSENESS = 0.10f;
	/** Limiares de proximidade que disparam as fases (40%, 60% e 80%). */
	public static final float[] PHASE_THRESHOLDS = {0.40f, 0.60f, 0.80f};
	/**
	 * Se true, o impacto causa dano de explosao em quem estiver no Overworld
	 * (quem estiver no Modo Total sobrevive) antes de ser arremessado para o Espaco.
	 * Se false, o impacto so teleporta, sem dano.
	 */
	public static final boolean IMPACT_KILLS = true;
	/** Teto de soldados vivos ao mesmo tempo (evita acumulo com muitos jogadores). */
	public static final int MAX_SOLDIERS = 24;
	/** Teto de misseis vivos ao mesmo tempo. */
	public static final int MAX_MISSILES = 16;
	/** Empurrao que cada missil devolvido que chega na Terra 2 da. */
	public static final float MISSILE_PUSH = 0.015f;

	// --- Segurar a Terra 2 ---
	/** Proximidade minima para conseguir segurar a Terra 2 pelo mapa normal. */
	public static final float HOLD_MIN_CLOSENESS = 0.35f;
	public static final float PUSH_BASE = 0.0008f;
	public static final float PUSH_TOTAL = 0.0012f;
	public static final float HOLD_COST = 0.5f;

	// --- Energia ---
	public static final float ENERGY_MAX = 100f;
	public static final float ENERGY_REGEN = 0.1f;

	// --- Devolver missil ---
	public static final float RETURN_COST = 15f;
	public static final double RETURN_RANGE = 16.0;
	public static final int RETURN_COOLDOWN = 15;

	// --- Modo Sentinela Total ---
	public static final int TOTAL_DURATION = 20 * 30; // 30 segundos
	public static final int PURIFY_RADIUS = 8;

	/**
	 * Direcao (unitaria) em que a Terra 2 aparece no ceu. Compartilhada entre cliente
	 * (desenho do planeta e dos aneis) e servidor (para onde os misseis devolvidos voam).
	 * Quanto mais perto, mais alto no ceu ela fica.
	 */
	public static Vec3d skyDir(float closeness) {
		double el = Math.toRadians(25.0 + 50.0 * closeness);
		double az = Math.toRadians(35.0);
		return new Vec3d(Math.sin(az) * Math.cos(el), Math.sin(el), -Math.cos(az) * Math.cos(el));
	}
}
