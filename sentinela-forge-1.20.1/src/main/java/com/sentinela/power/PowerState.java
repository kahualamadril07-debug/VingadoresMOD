package com.sentinela.power;

import com.sentinela.Config;

/** Estado dos poderes de um jogador (vive so no servidor, nao e salvo em disco). */
public class PowerState {
	public float energy = Config.ENERGY_MAX;
	public boolean flight;
	public boolean holding;
	/** Ticks restantes do Modo Sentinela Total (0 = desligado). */
	public int totalTicks;
	public int returnCooldown;
	public int blastCooldown;
	public int shieldCooldown;
	public int dashCooldown;
	public int shieldTicks;
	public boolean speed;
	public boolean charging;
	public int punchCharge;
}
