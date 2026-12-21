package com.sentinela.incursion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Salva o estado da incursao em disco (na pasta do mundo).
 * Sem isto, reiniciar o servidor no meio do evento apagava a incursao.
 */
public class IncursionSavedData extends SavedData {
	public boolean active;
	public float closeness;
	public int phase;
	public int maxPhase;
	public int tick;
	public int missileTimer;

	public static IncursionSavedData load(CompoundTag tag) {
		IncursionSavedData d = new IncursionSavedData();
		d.active = tag.getBoolean("active");
		d.closeness = tag.getFloat("closeness");
		d.phase = tag.getInt("phase");
		d.maxPhase = tag.getInt("maxPhase");
		d.tick = tag.getInt("tick");
		d.missileTimer = tag.getInt("missileTimer");
		return d;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		tag.putBoolean("active", active);
		tag.putFloat("closeness", closeness);
		tag.putInt("phase", phase);
		tag.putInt("maxPhase", maxPhase);
		tag.putInt("tick", tick);
		tag.putInt("missileTimer", missileTimer);
		return tag;
	}
}
