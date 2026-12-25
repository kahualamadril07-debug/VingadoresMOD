package com.fiskmods.heroes.client.particle;

/**
 * Port fiel de SHParticleType (1.7.10): tipos de partícula do mod — constantes originais preservadas;
 * spawn de partículas (cliente) na fase 4.
 */
public class SHParticleType {
   public static final SHParticleType SHADOW_SMOKE = new SHParticleType("shadowSmoke");
   public static final SHParticleType SHORT_FLAME = new SHParticleType("shortFlame");

   public final String name;

   public SHParticleType(String name) {
      this.name = name;
   }

   public void spawn(double x, double y, double z, double mx, double my, double mz) {
      // fiel: spawna partícula no cliente (fase 4)
   }
}
