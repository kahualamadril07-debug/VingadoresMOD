package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Griefing;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;

public class ModifierFlameBlast extends Modifier {
   public ModifierFlameBlast() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && Vars.AIMING.get(entity)) {
         float range = entry.get(PowerProperty.RANGE);
         MovingObjectPosition mop = Raytrace.rayTrace(entity, range, 4, 1.0F);
         if (mop != null) {
            if (mop.entityHit == null) {
               if (!entity.level.isClientSide
                  && mop.typeOfHit == MovingObjectType.BLOCK
                  && FiskServerUtils.canEntityEdit(entity, mop, null)
                  && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
                  Griefing.melt(entity.level, mop, GriefRules.FLAMEBLAST, 7, 3);
               }
            } else if (entry.get(PowerProperty.DAMAGE_PROFILE).apply(mop.entityHit, entity, ModDamageSources.BURN, true)
               && mop.entityHit instanceof LivingEntity) {
               double d0 = entity.getX() - mop.entityHit.getX();

               double d1;
               for (d1 = entity.getZ() - mop.entityHit.getZ(); d0 * d0 + d1 * d1 < 1.0E-4; d1 = (Math.random() - Math.random()) * 0.01) {
                  d0 = (Math.random() - Math.random()) * 0.01;
               }

               ((LivingEntity)mop.entityHit).knockBack(mop.entityHit, 0.0F, d0 * 50.0, d1 * 50.0);
            }
         }

         if (entity.level.isClientSide) {
            double length = mop != null && mop.hitInfo instanceof Double ? (Double)mop.hitInfo : range;
            float aiming = Vars.AIMING_TIMER.get(entity);
            float spread = 0.4F * aiming;
            float motion = 0.05F * aiming;
            Vec3 src = Vectors.getOffsetCoords(entity, -0.375, -0.2, 0.6);
            Vec3 dest = Vectors.getOffsetCoords(entity, 0.0, 0.0, length);
            length = src.distanceTo(dest);

            for (double point = 0.0; point <= length; point += 0.15) {
               Vec3 vec3 = Vectors.interpolateD(dest, src, point);
               SHParticleType.SHORT_FLAME
                  .spawn(
                     vec3.x + (Math.random() - 0.5) * spread,
                     vec3.y + (Math.random() - 0.5) * spread,
                     vec3.z + (Math.random() - 0.5) * spread,
                     (Math.random() - 0.5) * motion,
                     (Math.random() - 0.5) * motion,
                     (Math.random() - 0.5) * motion
                  );
            }
         }
      }
   }
}
