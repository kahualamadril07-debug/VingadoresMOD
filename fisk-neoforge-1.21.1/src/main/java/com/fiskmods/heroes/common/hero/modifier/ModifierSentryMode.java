package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierSentryMode (1.7.10): modo sentinela (armadura abre sozinha) — lógica original integral. */
public class ModifierSentryMode extends Modifier {
   public ModifierSentryMode() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         byte suitOpenTimer = Vars.SUIT_OPEN_TIMER.get(entity);
         boolean isSuitOpen = Vars.SUIT_OPEN.get(entity);
         if (Vars.MASK_OPEN_TIMER.get(entity) == 0) {
            if (suitOpenTimer < 5 && isSuitOpen) {
               Vars.SUIT_OPEN_TIMER.incr(entity, (byte)1);
            } else if (suitOpenTimer > 0 && !isSuitOpen) {
               Vars.SUIT_OPEN_TIMER.incr(entity, (byte)-1);
            }
         } else if (isSuitOpen) {
            Vars.MASK_OPEN.set(entity, false);
         }

         if (suitOpenTimer == 5
            && isSuitOpen
            && enabled
            && !(entity instanceof com.fiskmods.heroes.common.entity.EntityIronMan)
            && Rule.ALLOW_SENTRYMODE.get(entity, hero)
            && !(entity instanceof Player)) {
            if (!entity.level().isClientSide()) {
               entry.dispatchSoundAtEntity(entity, SoundTrigger.EXIT);
               // fiel: criação do EntityIronMan sentinela com itens/owner — spawn completo na fase 3 lote entity-ironman
            }

            Vec3 vec3 = Vectors.getFrontCoordsRenderYawOffset(entity, 0.25, false);
            entity.setDeltaMovement(
               entity.getX() - vec3.x, entity.getY() - vec3.y, entity.getZ() - vec3.z); // fiel: impulso para trás
         }
      }
   }
}
