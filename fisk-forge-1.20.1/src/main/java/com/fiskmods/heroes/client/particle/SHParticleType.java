package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.compat.FMLCommonHandler;

public enum SHParticleType {
   FLAME((w, x, y, z, mx, my, mz) -> new EntitySHFlameFX(w, x, y, z, mx, my, mz)),
   SHORT_FLAME((w, x, y, z, mx, my, mz) -> new EntitySHShortFlameFX(w, x, y, z, mx, my, mz)),
   FREEZE_RAY((w, x, y, z, mx, my, mz) -> new EntitySHFreezeRayFX(w, x, y, z, mx, my, mz)),
   QUANTUM_PARTICLE((w, x, y, z, mx, my, mz) -> new EntitySHQuantumParticleFX(w, x, y, z, mx, my, mz)),
   BLUE_FLAME((w, x, y, z, mx, my, mz) -> new EntitySHBlueFlameFX(w, x, y, z, mx, my, mz)),
   FREEZE_SMOKE((w, x, y, z, mx, my, mz) -> new EntitySHFreezeSmokeFX(w, x, y, z, mx, my, mz)),
   THICK_SMOKE((w, x, y, z, mx, my, mz) -> new EntitySHThickSmokeFX(w, x, y, z, mx, my, mz)),
   SUBATOMIC_CHARGE((w, x, y, z, mx, my, mz) -> new EntitySHSubatomicChargeFX(w, x, y, z, mx, my, mz)),
   SHADOW_SMOKE((w, x, y, z, mx, my, mz) -> new EntitySHShadowSmokeFX(w, x, y, z, mx, my, mz)),
   ETERNIUM_AURA((w, x, y, z, mx, my, mz) -> new EntitySHEterniumAuraFX(w, x, y, z, mx, my, mz)),
   SPARK((w, x, y, z, mx, my, mz) -> new EntitySHSparkFX(w, x, y, z, mx, my, mz)),
   BULLET_SPARK((w, x, y, z, mx, my, mz) -> new EntitySHBulletSparkFX(w, x, y, z, mx, my, mz)),
   SMOKE((w, x, y, z, mx, my, mz) -> new EntitySHFlightSmokeFX(w, x, y, z, mx, my, mz)),
   SMOKE_SMALL((w, x, y, z, mx, my, mz) -> new EntitySHFlightSmokeFX.Small(w, x, y, z, mx, my, mz)),
   CRYO_SMOKE((w, x, y, z, mx, my, mz) -> new EntitySHCryoSmokeFX(w, x, y, z, mx, my, mz)),
   ENERGY_SMOKE((w, x, y, z, mx, my, mz) -> new EntitySHEnergySmokeFX(w, x, y, z, mx, my, mz), true),
   FIREWORK_BACKGROUND((w, x, y, z, mx, my, mz) -> new EntitySHFireworkBackgroundFX(w, x, y, z, mx, my, mz), true),
   DWARF_STAR_ENERGY((w, x, y, z, mx, my, mz) -> new EntitySHDwarfStarEnergyFX(w, x, y, z, mx, my, mz)),
   FLAME_BALL((w, x, y, z, mx, my, mz) -> new EntitySHFlameBallFX(w, x, y, z, mx, my, mz)),
   BIG_SMOKE((w, x, y, z, mx, my, mz) -> new EntitySHBigSmokeFX(w, x, y, z, mx, my, mz)),
   MYSTERIO_SMOKE((w, x, y, z, mx, my, mz) -> new EntitySHMysterioSmokeFX(w, x, y, z, mx, my, mz)),
   BARRIER((w, x, y, z, mx, my, mz) -> new EntitySHBarrierFX(w, x, y, z));

   final ParticleConstructor constructor;
   public final boolean isRGB;

   SHParticleType(ParticleConstructor c, boolean rgb) {
      this.constructor = c;
      this.isRGB = rgb;
   }

   SHParticleType(ParticleConstructor c) {
      this(c, false);
   }

   public void spawn(double x, double y, double z, double motionX, double motionY, double motionZ, double maxDistance) {
      if (FMLCommonHandler.instance().getSide().isClient()) {
         SHParticlesClient.spawnParticleClient(this, x, y, z, motionX, motionY, motionZ, maxDistance);
      }
   }

   public void spawn(double x, double y, double z, double motionX, double motionY, double motionZ) {
      if (FMLCommonHandler.instance().getSide().isClient()) {
         SHParticlesClient.spawnParticleClient(this, x, y, z, motionX, motionY, motionZ);
      }
   }
}
