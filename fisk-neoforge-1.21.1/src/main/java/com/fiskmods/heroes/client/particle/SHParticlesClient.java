package com.fiskmods.heroes.client.particle;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Port fiel de SHParticlesClient (1.7.10): spawn com regras de configuração/distância.
 * field_74362_aa (particles setting) vira Options.particles(); o spawn acontece via
 * ParticleEngine.createParticle/add do cliente. BarrierFX/provider e o bind manual
 * de textura da camada SH entram nos lotes fisktag/render.
 */
public class SHParticlesClient {
   private static final ResourceLocation PARTICLE_TEXTURES = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/particle/particles.png");
   public static final int FX_LAYERS = 5;
   public static final int LAYER_SH = 4;

   public SHParticlesClient() {
   }

   public static Particle spawnParticleClient(
      SHParticleType type, double x, double y, double z, double motionX, double motionY, double motionZ, double maxDistance
   ) {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null && mc.player != null && mc.particleEngine != null && mc.level != null && mc.level.isClientSide()) {
         Options options = mc.options;
         int particleSetting = options.particles().get() == ParticleStatus.MINIMAL ? 2 : options.particles().get() == ParticleStatus.DECREASED ? 1 : 0;
         if (type == SHParticleType.QUANTUM_PARTICLE) {
            particleSetting = 0;
         }

         if (particleSetting == 1 && mc.level.random.nextInt(3) == 0) {
            particleSetting = 2;
         }

         maxDistance = Math.min(options.renderDistance().get() * 16, maxDistance);
         LocalPlayer player = mc.player;
         double diffX = player.getX() - x;
         double diffY = player.getY() - y;
         double diffZ = player.getZ() - z;
         boolean flag = type != SHParticleType.QUANTUM_PARTICLE;
         if (diffX * diffX + diffY * diffY + diffZ * diffZ > maxDistance * maxDistance && flag) {
            return null;
         }

         if (particleSetting > 1) {
            return null;
         }

         try {
            return mc.particleEngine.createParticle(type.particle(), x, y, z, motionX, motionY, motionZ);
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      return null;
   }

   public static Particle spawnParticleClient(SHParticleType type, double x, double y, double z, double motionX, double motionY, double motionZ) {
      return spawnParticleClient(type, x, y, z, motionX, motionY, motionZ, 64.0);
   }

   public static Particle spawnParticleClient(Particle particle, double maxDistance) {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null && mc.player != null && mc.particleEngine != null && mc.level != null && mc.level.isClientSide()) {
         int particleSetting = mc.options.particles().get() == ParticleStatus.MINIMAL ? 2 : mc.options.particles().get() == ParticleStatus.DECREASED ? 1 : 0;
         if (particleSetting == 1 && mc.level.random.nextInt(3) == 0) {
            particleSetting = 2;
         }

         LocalPlayer player = mc.player;
         double diffX = player.getX() - particle.getPos().x;
         double diffY = player.getY() - particle.getPos().y;
         double diffZ = player.getZ() - particle.getPos().z;
         if (diffX * diffX + diffY * diffY + diffZ * diffZ > maxDistance * maxDistance) {
            return null;
         }

         if (particleSetting > 1) {
            return null;
         }

         mc.particleEngine.add(particle);
         return particle;
      } else {
         return null;
      }
   }

   public static Particle spawnParticleClient(Particle particle) {
      return spawnParticleClient(particle, Math.min(Minecraft.getInstance().options.renderDistance().get() * 16, 64));
   }

   public static int getParticlesInWorld(List[] list) {
      int i = 0;

      for (int j = 0; j < list.length - 1; j++) {
         i += list[j].size();
      }

      return i;
   }

   // fiel: camada SH ligava particles.png no GL imediato — no 1.21.1 o sheet é do engine
   public static void bindParticleTextures(int layer) {
      if (layer == 4) {
         // NOTA: bind manual substituído pelo ParticleRenderType do engine (lote render)
      }
   }

   // providers de cliente por tipo (sprite sets do atlas de partículas)
   @SuppressWarnings("unchecked")
   public static void registerProviders(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.FLAME.particle(), EntitySHFlameFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.SHORT_FLAME.particle(), EntitySHShortFlameFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.FREEZE_RAY.particle(), EntitySHFreezeRayFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.QUANTUM_PARTICLE.particle(), EntitySHQuantumParticleFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.BLUE_FLAME.particle(), EntitySHBlueFlameFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.FREEZE_SMOKE.particle(), EntitySHFreezeSmokeFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.THICK_SMOKE.particle(), EntitySHThickSmokeFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.SUBATOMIC_CHARGE.particle(), EntitySHSubatomicChargeFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.SHADOW_SMOKE.particle(), EntitySHShadowSmokeFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.ETERNIUM_AURA.particle(), EntitySHEterniumAuraFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.SPARK.particle(), EntitySHSparkFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.BULLET_SPARK.particle(), EntitySHBulletSparkFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.SMOKE.particle(), EntitySHFlightSmokeFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.SMOKE_SMALL.particle(), EntitySHFlightSmokeFX.SmallProvider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.CRYO_SMOKE.particle(), EntitySHCryoSmokeFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.ENERGY_SMOKE.particle(), EntitySHEnergySmokeFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.FIREWORK_BACKGROUND.particle(), EntitySHFireworkBackgroundFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.DWARF_STAR_ENERGY.particle(), EntitySHDwarfStarEnergyFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.FLAME_BALL.particle(), EntitySHFlameBallFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.BIG_SMOKE.particle(), EntitySHBigSmokeFX.Provider::new);
      event.registerSpriteSet((net.minecraft.core.particles.ParticleType<net.minecraft.client.particle.SimpleParticleType>) (Object) SHParticleType.MYSTERIO_SMOKE.particle(), EntitySHMysterioSmokeFX.Provider::new);
      // NOTA: BARRIER provider com EntitySHBarrierFX no lote fisktag (Fase 5)
   }
}
