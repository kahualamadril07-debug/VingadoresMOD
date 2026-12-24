package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.particle.EntitySHCloudSmokeFX;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public class RenderPropCloud extends AbstractRenderPropCloud {
   public RenderPropCloud() {
   }

   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.END && this.cloudHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.isActive(entity)) {
         JsonCloud cloud = HolderAccess.get(this.cloudHolder);
         if (cloud != null) {
            double x = entity.getX();
            double y = entity.getBoundingBox().minY + entity.height / 2.0F;
            double z = entity.getZ();
            double spread = 0.2F;
            double m = 1.0;
            double m1 = 0.0;
            int thickness = 4;
            if (FiskHeroes.proxy.isClientPlayer(entity) && Minecraft.getInstance().gameSettings.thirdPersonView == 0) {
               spread *= 6.0;
               m = -0.5;
               thickness = 1;
            }

            for (int i = 0; i < thickness; i++) {
               EntitySHCloudSmokeFX particle = new EntitySHCloudSmokeFX(
                  entity.level,
                  cloud.color,
                  x + (Math.random() * 2.0 - 1.0) * spread,
                  y + (Math.random() * 2.0 - 1.0) * spread,
                  z + (Math.random() * 2.0 - 1.0) * spread,
                  entity.getDeltaMovement().x * m + (Math.random() * 2.0 - 1.0) * m1,
                  entity.getDeltaMovement().y * m + (Math.random() * 2.0 - 1.0) * m1,
                  entity.getDeltaMovement().z * m + (Math.random() * 2.0 - 1.0) * m1
               );
               SHParticlesClient.spawnParticleClient(particle);
            }
         }
      }
   }

   public static class Effect extends AbstractRenderPropCloud.Effect<RenderPropCloud> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropCloud();
      }
   }
}
