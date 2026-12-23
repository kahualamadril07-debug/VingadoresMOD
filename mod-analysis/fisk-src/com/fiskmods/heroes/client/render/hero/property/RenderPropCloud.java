package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.particle.EntitySHCloudSmokeFX;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.common.hero.HeroIteration;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;

public class RenderPropCloud extends AbstractRenderPropCloud {
   public RenderPropCloud() {
   }

   @Override
   void onClientTick(EntityLivingBase entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.END && this.cloudHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.isActive(entity)) {
         JsonCloud cloud = HolderAccess.get(this.cloudHolder);
         if (cloud != null) {
            double x = entity.field_70165_t;
            double y = entity.field_70121_D.field_72338_b + entity.field_70131_O / 2.0F;
            double z = entity.field_70161_v;
            double spread = 0.2F;
            double m = 1.0;
            double m1 = 0.0;
            int thickness = 4;
            if (FiskHeroes.proxy.isClientPlayer(entity) && Minecraft.func_71410_x().field_71474_y.field_74320_O == 0) {
               spread *= 6.0;
               m = -0.5;
               thickness = 1;
            }

            for (int i = 0; i < thickness; i++) {
               EntitySHCloudSmokeFX particle = new EntitySHCloudSmokeFX(
                  entity.field_70170_p,
                  cloud.color,
                  x + (Math.random() * 2.0 - 1.0) * spread,
                  y + (Math.random() * 2.0 - 1.0) * spread,
                  z + (Math.random() * 2.0 - 1.0) * spread,
                  entity.field_70159_w * m + (Math.random() * 2.0 - 1.0) * m1,
                  entity.field_70181_x * m + (Math.random() * 2.0 - 1.0) * m1,
                  entity.field_70179_y * m + (Math.random() * 2.0 - 1.0) * m1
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
