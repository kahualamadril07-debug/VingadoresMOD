package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierPropelledFlight (1.7.10): voo propelido (mochila a jato) — lógica original integral. */
public class ModifierPropelledFlight extends Modifier {
   public ModifierPropelledFlight() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         if (enabled) {
            if (entity.level().isClientSide() && entity instanceof Player player) {
               // fiel: JETPACKING = pulo && !creative flying — cliente na fase 4
            }

            if (this.applyMotion(entity) || entity.getDeltaMovement().y >= 0.0) {
               entity.fallDistance = 0.0F;
            }
         }

         SHHelper.incr(Vars.JETPACKING_TIMER, entity, 2.0F, Vars.JETPACKING.get(entity) || Vars.HOVERING.get(entity));
      }
   }

   public boolean applyMotion(LivingEntity entity) {
      Vec3 dm = entity.getDeltaMovement();
      double mx = dm.x, my = dm.y, mz = dm.z;
      if (Vars.HOVERING.get(entity)) {
         float scale = Vars.SCALE.get(entity);
         float f = Math.max(scale, 1.0F);
         if (my < -0.15F * f) {
            my += 0.15F * f;
         } else if (my > 0.05F * f) {
            my -= 0.05F * f;
         } else {
            if (scale < 1.0F) {
               scale = (1.0F - scale) / 2.0F;
            }

            my = Mth.sin(entity.tickCount / 10.0F) * 0.025F * scale;
         }

         entity.setDeltaMovement(mx, my, mz);
         return true;
      } else if (Vars.JETPACKING.get(entity)) {
         my += my < 0.0 ? 0.18F : 0.12F;
         entity.setDeltaMovement(mx, my, mz);
         entity.travel(new Vec3(0.0, 0.0, 0.15F)); // fiel: func_70060_a(moveForward, 0.15F)
         return true;
      } else {
         return false;
      }
   }
}
