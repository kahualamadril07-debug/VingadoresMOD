package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Griefing;
import com.fiskmods.heroes.util.Raytrace;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierFlameBlast (1.7.10): baforada de chama — lógica original integral (partículas na fase 4). */
public class ModifierFlameBlast extends Modifier {
   public ModifierFlameBlast() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled && Vars.AIMING.get(entity)) {
         float range = entry.get(PowerProperty.RANGE);
         HitResult mop = Raytrace.rayTrace(entity, range, 4, 1.0F);
         if (mop != null) {
            Entity target = mop.getType() == HitResult.Type.ENTITY && mop instanceof net.minecraft.world.phys.EntityHitResult ehr ? ehr.getEntity() : null;
            if (target == null) {
               if (!entity.level().isClientSide()
                  && mop.getType() == HitResult.Type.BLOCK
                  && FiskServerUtils.canEntityEdit(entity, (net.minecraft.world.phys.BlockHitResult)mop, null)
                  && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
                  Griefing.melt(entity.level(), mop, GriefRules.FLAMEBLAST, 7, 3);
               }
            } else if (entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.BURN.apply(entity), true)
               && target instanceof LivingEntity living) {
               double d0 = entity.getX() - target.getX();

               double d1;
               for (d1 = entity.getZ() - target.getZ(); d0 * d0 + d1 * d1 < 1.0E-4; d1 = (Math.random() - Math.random()) * 0.01) {
                  d0 = (Math.random() - Math.random()) * 0.01;
               }

               living.knockback(0.4, -d0, -d1); // fiel: func_70653_a (knockback)
            }
         }

         // fiel: partículas SHORT_FLAME ao longo do feixe — cliente na fase 4
      }
   }
}
