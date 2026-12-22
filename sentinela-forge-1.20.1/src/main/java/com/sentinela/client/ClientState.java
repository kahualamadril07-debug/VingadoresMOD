package com.sentinela.client;

/** Copia local (no cliente) do estado enviado pelo servidor, mais valores suavizados para os efeitos. */
public final class ClientState {
	private ClientState() {}

	// vindo do servidor
	public static boolean active;
	public static float closeness;
	public static int phase;
	public static float energy = 100.0f;
	public static boolean flight;
	public static int totalTicks;
	public static boolean holding;
	public static boolean speed;
	public static int shieldTicks;

	// suavizados
	/** Proximidade "desenhada": sobe/desce devagar, entao a Terra 2 recua suavemente na vitoria. */
	public static float display;
	/** 0..1, quanto os aneis estao visiveis. */
	public static float holdFade;
	public static int time;

	public static void tick() {
		time++;
		float target = active ? closeness : 0.0f;
		display += (target - display) * 0.08f;
		if (Math.abs(target - display) < 0.001f) {
			display = target;
		}
		holdFade += ((holding ? 1.0f : 0.0f) - holdFade) * 0.15f;
		if (holdFade < 0.01f && !holding) {
			holdFade = 0.0f;
		}
	}
}
