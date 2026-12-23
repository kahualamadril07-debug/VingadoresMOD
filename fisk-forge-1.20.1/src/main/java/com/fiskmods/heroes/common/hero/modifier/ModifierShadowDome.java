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
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ModifierShadowDome extends Modifier {
   public static final String KEY = "SHADOWDOME";

   public ModifierShadowDome() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flag = Vars.LIGHTSOUT.get(entity);
         if (!entity.worldObj.isRemote) {
            int id = Vars.LIGHTSOUT_ID.get(entity);
            if (id > -1 && !(entity.worldObj.getEntityByID(id) instanceof EntityShadowDome)) {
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
                  Vec3 src = Vectors.getSideCoordsRenderYawOffset(entity, 0.5, false).addVector(0.0, 0.25, 0.0);
                  Vec3 dest = src.addVector(0.0, 16.0, 0.0);
                  double length = src.distanceTo(dest);
                  float s = 0.0F * t;

                  for (double p = 0.0; p <= length; p += 0.15F) {
                     Vec3 vec3 = Vectors.interpolateD(dest, src, p);
                     SHParticleType.SHADOW_SMOKE
                        .spawn(
                           vec3.xCoord + (Math.random() - 0.5) * s,
                           vec3.yCoord + (Math.random() - 0.5) * s,
                           vec3.zCoord + (Math.random() - 0.5) * s,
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
            if (flag && !entity.worldObj.isRemote) {
               EntityShadowDome dome = new EntityShadowDome(entity.worldObj, entity, entry);
               Vars.LIGHTSOUT_ID.set(entity, dome.getEntityId()).sync();
               Vars.LIGHTSOUT.set(entity, false).sync();
               entity.worldObj.spawnEntityInWorld(dome);
            }
         }
      }
   }
}
