package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Port fiel de SHParticleType (1.7.10): tipos de partícula do mod.
 * No 1.21.1 cada tipo é um SimpleParticleType registrado (DeferredRegister);
 * os providers de cliente são ligados em SHParticlesClient.registerProviders.
 * isRGB é preservado do original (EnergySmoke/FireworkBackground).
 */
public enum SHParticleType {
   FLAME("flame"),
   SHORT_FLAME("short_flame"),
   FREEZE_RAY("freeze_ray"),
   QUANTUM_PARTICLE("quantum_particle"),
   BLUE_FLAME("blue_flame"),
   FREEZE_SMOKE("freeze_smoke"),
   THICK_SMOKE("thick_smoke"),
   SUBATOMIC_CHARGE("subatomic_charge"),
   SHADOW_SMOKE("shadow_smoke"),
   ETERNIUM_AURA("eternium_aura"),
   SPARK("spark"),
   BULLET_SPARK("bullet_spark"),
   SMOKE("smoke"),
   SMOKE_SMALL("smoke_small"),
   CRYO_SMOKE("cryo_smoke"),
   ENERGY_SMOKE("energy_smoke", true),
   FIREWORK_BACKGROUND("firework_background", true),
   DWARF_STAR_ENERGY("dwarf_star_energy"),
   FLAME_BALL("flame_ball"),
   BIG_SMOKE("big_smoke"),
   MYSTERIO_SMOKE("mysterio_smoke"),
   BARRIER("barrier");

   private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLE_TYPES =
      DeferredRegister.create(Registries.PARTICLE_TYPE, FiskHeroes.MODID);

   private final String name;
   public final boolean isRGB;
   private SimpleParticleType particle;

   SHParticleType(String name, boolean rgb) {
      this.name = name;
      this.isRGB = rgb;
   }

   SHParticleType(String name) {
      this(name, false);
   }

   // registro dos tipos no mod bus (chamado uma vez na construção do mod)
   public static DeferredRegister<net.minecraft.core.particles.ParticleType<?>> initTypes() {
      for (SHParticleType type : values()) {
         PARTICLE_TYPES.register(type.name, () -> {
            SimpleParticleType created = new SimpleParticleType(false);
            type.particle = created;
            return created;
         });
      }

      return PARTICLE_TYPES;
   }

   public net.minecraft.core.particles.ParticleType<?> particle() {
      return this.particle;
   }

   public ResourceLocation id() {
      return ResourceLocation.fromNamespaceAndPath(FiskHeroes.MODID, this.name);
   }

   public void spawn(double x, double y, double z, double motionX, double motionY, double motionZ, double maxDistance) {
      SHParticlesClient.spawnParticleClient(this, x, y, z, motionX, motionY, motionZ, maxDistance);
   }

   public void spawn(double x, double y, double z, double motionX, double motionY, double motionZ) {
      SHParticlesClient.spawnParticleClient(this, x, y, z, motionX, motionY, motionZ);
   }
}
