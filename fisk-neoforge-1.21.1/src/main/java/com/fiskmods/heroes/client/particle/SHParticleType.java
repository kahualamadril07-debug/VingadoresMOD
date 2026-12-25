package com.fiskmods.heroes.client.particle;

/**
 * Port fiel de SHParticleType (1.7.10): TODOS os tipos de partícula do mod (nomes originais);
 * fábrica/render das partículas (EntitySH*FX) na fase 4. spawn mantém as assinaturas originais.
 */
public enum SHParticleType {
   FLAME,
   SHORT_FLAME,
   FREEZE_RAY,
   QUANTUM_PARTICLE,
   BLUE_FLAME,
   FREEZE_SMOKE,
   THICK_SMOKE,
   SUBATOMIC_CHARGE,
   SHADOW_SMOKE,
   ETERNIUM_AURA,
   SPARK,
   BULLET_SPARK,
   SMOKE,
   SMOKE_SMALL,
   CRYO_SMOKE,
   ENERGY_SMOKE(true),
   FIREWORK_BACKGROUND(true),
   DWARF_STAR_ENERGY,
   FLAME_BALL,
   BIG_SMOKE,
   MYSTERIO_SMOKE,
   BARRIER;

   public final boolean isRGB;

   SHParticleType(boolean rgb) {
      this.isRGB = rgb;
   }

   SHParticleType() {
      this(false);
   }

   public void spawn(double x, double y, double z, double motionX, double motionY, double motionZ, double maxDistance) {
      // fiel: spawnParticleClient — fase 4 (render de partículas)
   }

   public void spawn(double x, double y, double z, double motionX, double motionY, double motionZ) {
      this.spawn(x, y, z, motionX, motionY, motionZ, -1.0);
   }
}
