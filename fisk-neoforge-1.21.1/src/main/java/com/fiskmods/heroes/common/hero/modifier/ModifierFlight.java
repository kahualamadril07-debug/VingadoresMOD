package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.WorldHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierFlight (1.7.10): voo pairado (Superman) — lógica original integral (input de cliente na fase 4). */
public class ModifierFlight extends Modifier {
   public ModifierFlight() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         boolean flag = !entity.onGround();
         if (entity instanceof Player player) {
            flag &= !player.getAbilities().flying;
         }

         if (flag) {
            if (entity.level().isClientSide() && Vars.PREV_ON_GROUND.get(entity)) {
               entry.dispatchSoundAtEntity(entity, SoundTrigger.TAKEOFF);
            }

            float g = WorldHelper.getExtraGravity(entity);
            boolean hovering = Vars.HOVERING.get(entity);
            Vec3 dm = entity.getDeltaMovement();
            double mx = dm.x, my = dm.y, mz = dm.z;
            if (!entity.isInWater()) {
               if (hovering) {
                  float scale = Vars.SCALE.get(entity);
                  float f = Math.max(scale, 1.0F);
                  if (my < -0.125F * f) {
                     my += 0.125F * f - g;
                  } else if (my > 0.05F * f) {
                     my -= 0.05F * f + g;
                  } else {
                     if (scale < 1.0F) {
                        scale = (1.0F - scale) / 2.0F;
                     }

                     my = Mth.sin(entity.tickCount / 15.0F) * 0.025F * scale - g;
                  }
               } else if (my - g < 0.0) {
                  my += 0.07 - g;
               }
            }

            entity.setDeltaMovement(mx, my, mz);
            // fiel: controle WASD do jogador local — cliente na fase 4
         } else if (entity.level().isClientSide() && entity.onGround() && !Vars.PREV_ON_GROUND.get(entity)) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.LAND);
         }

         entity.fallDistance = 0.0F;
      }
   }
}
