package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.EntityFX;
import net.minecraft.resources.ResourceLocation;

public class SHParticlesClient {
   private static final ResourceLocation PARTICLE_TEXTURES = new ResourceLocation("fiskheroes", "textures/particle/particles.png");
   public static final int FX_LAYERS = 5;
   public static final int LAYER_SH = 4;
   @SideOnly(Side.CLIENT)
   private static final Minecraft MC = Minecraft.getInstance();

   public SHParticlesClient() {
   }

   @SideOnly(Side.CLIENT)
   public static EntityFX spawnParticleClient(
      SHParticleType type, double x, double y, double z, double motionX, double motionY, double motionZ, double maxDistance
   ) {
      if (MC != null && MC.renderViewEntity != null && MC.effectRenderer != null && MC.theWorld != null && MC.theWorld.isClientSide) {
         int particleSetting = MC.gameSettings.particleSetting;
         if (type == SHParticleType.QUANTUM_PARTICLE) {
            particleSetting = 0;
         }

         if (particleSetting == 1 && MC.theWorld.random.nextInt(3) == 0) {
            particleSetting = 2;
         }

         maxDistance = Math.min(MC.gameSettings.renderDistanceChunks * 16, maxDistance);
         double diffX = MC.renderViewEntity.getX() - x;
         double diffY = MC.renderViewEntity.getY() - y;
         double diffZ = MC.renderViewEntity.getZ() - z;
         boolean flag = type != SHParticleType.QUANTUM_PARTICLE;
         if (diffX * diffX + diffY * diffY + diffZ * diffZ > maxDistance * maxDistance && flag) {
            return null;
         }

         if (particleSetting > 1) {
            return null;
         }

         try {
            EntityFX particle = type.constructor.instantiate(MC.theWorld, x, y, z, motionX, motionY, motionZ);
            MC.effectRenderer.addEffect(particle);
            return particle;
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      return null;
   }

   @SideOnly(Side.CLIENT)
   public static EntityFX spawnParticleClient(SHParticleType type, double x, double y, double z, double motionX, double motionY, double motionZ) {
      return spawnParticleClient(type, x, y, z, motionX, motionY, motionZ, 64.0);
   }

   @SideOnly(Side.CLIENT)
   public static EntityFX spawnParticleClient(EntityFX particle, double maxDistance) {
      if (MC != null && MC.renderViewEntity != null && MC.effectRenderer != null && MC.theWorld != null && MC.theWorld.isClientSide) {
         int particleSetting = MC.gameSettings.particleSetting;
         if (particleSetting == 1 && MC.theWorld.random.nextInt(3) == 0) {
            particleSetting = 2;
         }

         double diffX = MC.renderViewEntity.getX() - particle.getX();
         double diffY = MC.renderViewEntity.getY() - particle.getY();
         double diffZ = MC.renderViewEntity.getZ() - particle.getZ();
         if (diffX * diffX + diffY * diffY + diffZ * diffZ > maxDistance * maxDistance) {
            return null;
         }

         if (particleSetting > 1) {
            return null;
         }

         MC.effectRenderer.addEffect(particle);
         return particle;
      } else {
         return null;
      }
   }

   @SideOnly(Side.CLIENT)
   public static EntityFX spawnParticleClient(EntityFX particle) {
      return spawnParticleClient(particle, Math.min(MC.gameSettings.renderDistanceChunks * 16, 64));
   }

   @SideOnly(Side.CLIENT)
   public static int getParticlesInWorld(List[] list) {
      int i = 0;

      for (int j = 0; j < list.length - 1; j++) {
         i += list[j].size();
      }

      return i;
   }

   @SideOnly(Side.CLIENT)
   public static void bindParticleTextures(int layer) {
      if (layer == 4) {
         MC.getTextureManager().bindTexture(PARTICLE_TEXTURES);
      }
   }
}
