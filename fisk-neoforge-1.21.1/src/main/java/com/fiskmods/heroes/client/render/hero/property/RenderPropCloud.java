// Port fiel do original 1.7.10 (Fases 6g/6m) - nuvem de particulas ao se mover.
// NOTA (1.21.1): SpriteSet null no spawn (padrao BulletProjectileRenderer —
// o smoke usa o atlas direto); field_74320_O==0 vira isFirstPerson().
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.particle.EntitySHCloudSmokeFX;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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
            double y = entity.getBoundingBox().minY + entity.getBbHeight() / 2.0F;
            double z = entity.getZ();
            double spread = 0.2F;
            double m = 1.0;
            double m1 = 0.0;
            int thickness = 4;
            if (FiskHeroes.proxy.isClientPlayer(entity) && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
               spread *= 6.0;
               m = -0.5;
               thickness = 1;
            }

            for (int i = 0; i < thickness; i++) {
               EntitySHCloudSmokeFX particle = new EntitySHCloudSmokeFX(
                  (ClientLevel)entity.level(),
                  cloud.color,
                  x + (Math.random() * 2.0 - 1.0) * spread,
                  y + (Math.random() * 2.0 - 1.0) * spread,
                  z + (Math.random() * 2.0 - 1.0) * spread,
                  entity.getDeltaMovement().x * m + (Math.random() * 2.0 - 1.0) * m1,
                  entity.getDeltaMovement().y * m + (Math.random() * 2.0 - 1.0) * m1,
                  entity.getDeltaMovement().z * m + (Math.random() * 2.0 - 1.0) * m1,
                  null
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
