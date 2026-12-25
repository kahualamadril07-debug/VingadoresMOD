package com.fiskmods.heroes.common.event;

import net.minecraft.nbt.CompoundTag;

/**
 * Port fiel (decl) de TickrateHandler (1.7.10): tickrate dinâmico (slow-motion).
 * Adaptacao 1.21.1: o hack de reflection no Timer do cliente não existe mais;
 * clientTickrate/forceSlow preservados (consumidores: throttle de scroll e sons).
 * Manipulação real de tickrate: fase 7 (comando forceslow/servidor).
 */
public enum TickrateHandler {
   INSTANCE;

   public static float clientTickrate = 20.0F;
   public float forceSlow;

   TickrateHandler() {
   }

   public void readFromNBT(CompoundTag nbt) {
      this.forceSlow = nbt.getFloat("ForceSlow");
   }

   public void writeToNBT(CompoundTag nbt) {
      nbt.putFloat("ForceSlow", this.forceSlow);
   }
}
