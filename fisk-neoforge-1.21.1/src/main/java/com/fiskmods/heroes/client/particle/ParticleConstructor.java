package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;

/** Port fiel de ParticleConstructor (1.7.10): fábrica de partículas por tipo. */
public interface ParticleConstructor {
   Particle create(ClientLevel var1, double var2, double var4, double var6, double var8, double var10, double var12) throws Exception;

   default Particle instantiate(ClientLevel level, double x, double y, double z, double mx, double my, double mz) throws Exception {
      return this.create(level, x, y, z, mx, my, mz);
   }
}
