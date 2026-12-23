package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

public class ModifierShadowDome extends Modifier {
   public static final String KEY = "SHADOWDOME";

   public ModifierShadowDome() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flag = Vars.LIGHTSOUT.get(entity);
         if (!entity.field_70170_p.field_72995_K) {
            int id = Vars.LIGHTSOUT_ID.get(entity);
            if (id > -1 && !(entity.field_70170_p.func_73045_a(id) instanceof EntityShadowDome)) {
               Vars.LIGHTSOUT_ID.set(entity, -1).sync();
            }
         } else {
            if (FiskHeroes.proxy.isClientPlayer(entity)) {
               Vars.LIGHTSOUT.set(entity, Vars.LIGHTSOUT_ID.get(entity) == -1 && hero.isKeyPressed(entity, "SHADOWDOME")).sync();
            }

            float f;
            if (flag && (f = Vars.LIGHTSOUT_TIMER.get(entity)) > -1.0F) {
               float t = FiskMath.animate(f, 1.0F, 0.0F, 0.3F, 0.2F);
               if (t >= 1.0F) {
                  Vec3 src = Vectors.getSideCoordsRenderYawOffset(entity, 0.5, false).func_72441_c(0.0, 0.25, 0.0);
                  Vec3 dest = src.func_72441_c(0.0, 16.0, 0.0);
                  double length = src.func_72438_d(dest);
                  float s = 0.0F * t;

                  for (double p = 0.0; p <= length; p += 0.15F) {
                     Vec3 vec3 = Vectors.interpolateD(dest, src, p);
                     SHParticleType.SHADOW_SMOKE
                        .spawn(
                           vec3.field_72450_a + (Math.random() - 0.5) * s,
                           vec3.field_72448_b + (Math.random() - 0.5) * s,
                           vec3.field_72449_c + (Math.random() - 0.5) * s,
                           0.0,
                           0.1F,
                           0.0
                        );
                  }
               }
            }
         }

         SHHelper.incr(Vars.LIGHTSOUT_TIMER, entity, entry.get(PowerProperty.CHARGE_TIME).intValue(), flag);
         if (!flag || Vars.LIGHTSOUT_TIMER.get(entity) >= 1.0F) {
            Vars.LIGHTSOUT_TIMER.set(entity, 0.0F);
            Vars.LIGHTSOUT_TIMER.getPrevData().set(entity, 0.0F);
            if (flag && !entity.field_70170_p.field_72995_K) {
               EntityShadowDome dome = new EntityShadowDome(entity.field_70170_p, entity, entry);
               Vars.LIGHTSOUT_ID.set(entity, dome.func_145782_y()).sync();
               Vars.LIGHTSOUT.set(entity, false).sync();
               entity.field_70170_p.func_72838_d(dome);
            }
         }
      }
   }
}
