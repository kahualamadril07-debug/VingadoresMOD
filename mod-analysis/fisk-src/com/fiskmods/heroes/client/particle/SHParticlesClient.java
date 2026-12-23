package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.util.ResourceLocation;

public class SHParticlesClient {
   private static final ResourceLocation PARTICLE_TEXTURES = new ResourceLocation("fiskheroes", "textures/particle/particles.png");
   public static final int FX_LAYERS = 5;
   public static final int LAYER_SH = 4;
   @SideOnly(Side.CLIENT)
   private static final Minecraft MC = Minecraft.func_71410_x();

   public SHParticlesClient() {
   }

   @SideOnly(Side.CLIENT)
   public static EntityFX spawnParticleClient(
      SHParticleType type, double x, double y, double z, double motionX, double motionY, double motionZ, double maxDistance
   ) {
      if (MC != null && MC.field_71451_h != null && MC.field_71452_i != null && MC.field_71441_e != null && MC.field_71441_e.field_72995_K) {
         int particleSetting = MC.field_71474_y.field_74362_aa;
         if (type == SHParticleType.QUANTUM_PARTICLE) {
            particleSetting = 0;
         }

         if (particleSetting == 1 && MC.field_71441_e.field_73012_v.nextInt(3) == 0) {
            particleSetting = 2;
         }

         maxDistance = Math.min(MC.field_71474_y.field_151451_c * 16, maxDistance);
         double diffX = MC.field_71451_h.field_70165_t - x;
         double diffY = MC.field_71451_h.field_70163_u - y;
         double diffZ = MC.field_71451_h.field_70161_v - z;
         boolean flag = type != SHParticleType.QUANTUM_PARTICLE;
         if (diffX * diffX + diffY * diffY + diffZ * diffZ > maxDistance * maxDistance && flag) {
            return null;
         }

         if (particleSetting > 1) {
            return null;
         }

         try {
            EntityFX particle = type.constructor.instantiate(MC.field_71441_e, x, y, z, motionX, motionY, motionZ);
            MC.field_71452_i.func_78873_a(particle);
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
      if (MC != null && MC.field_71451_h != null && MC.field_71452_i != null && MC.field_71441_e != null && MC.field_71441_e.field_72995_K) {
         int particleSetting = MC.field_71474_y.field_74362_aa;
         if (particleSetting == 1 && MC.field_71441_e.field_73012_v.nextInt(3) == 0) {
            particleSetting = 2;
         }

         double diffX = MC.field_71451_h.field_70165_t - particle.field_70165_t;
         double diffY = MC.field_71451_h.field_70163_u - particle.field_70163_u;
         double diffZ = MC.field_71451_h.field_70161_v - particle.field_70161_v;
         if (diffX * diffX + diffY * diffY + diffZ * diffZ > maxDistance * maxDistance) {
            return null;
         }

         if (particleSetting > 1) {
            return null;
         }

         MC.field_71452_i.func_78873_a(particle);
         return particle;
      } else {
         return null;
      }
   }

   @SideOnly(Side.CLIENT)
   public static EntityFX spawnParticleClient(EntityFX particle) {
      return spawnParticleClient(particle, Math.min(MC.field_71474_y.field_151451_c * 16, 64));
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
         MC.func_110434_K().func_110577_a(PARTICLE_TEXTURES);
      }
   }
}
