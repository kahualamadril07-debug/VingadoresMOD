package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.WorldHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;

public class ModifierFlight extends Modifier {
   public ModifierFlight() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flag = !entity.onGround;
         if (entity instanceof Player) {
            flag &= !((Player)entity).getAbilities.flying;
         }

         if (flag) {
            if (entity.level.isClientSide && Vars.PREV_ON_GROUND.get(entity)) {
               entry.dispatchSoundAtEntity(entity, SoundTrigger.TAKEOFF);
            }

            float g = WorldHelper.getExtraGravity(entity);
            boolean hovering = Vars.HOVERING.get(entity);
            if (!entity.isInWater()) {
               if (hovering) {
                  float scale = Vars.SCALE.get(entity);
                  float f = Math.max(scale, 1.0F);
                  if (entity.getDeltaMovement().y < -0.125F * f) {
                     entity.getDeltaMovement().y += 0.125F * f - g;
                  } else if (entity.getDeltaMovement().y > 0.05F * f) {
                     entity.getDeltaMovement().y -= 0.05F * f + g;
                  } else {
                     if (scale < 1.0F) {
                        scale = (1.0F - scale) / 2.0F;
                     }

                     entity.motionY = Mth.sin(entity.tickCount / 15.0F) * 0.025F * scale - g;
                  }
               } else if (entity.getDeltaMovement().y - g < 0.0) {
                  entity.getDeltaMovement().y += 0.07 - g;
               }
            }

            if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity)) {
               float f = entry.get(PowerProperty.SPEED) / 0.1F;
               if (hovering) {
                  f *= 0.2F;
               }

               if (Vars.SPEEDING.get(entity)) {
                  f *= Vars.SPEED.get(entity).byteValue() * 1.1F;
               }

               if (entity.isSprinting()) {
                  f *= 1.2F;
               }

               entity.moveFlying(entity.xxa, entity.zza, 0.075F * f);
               f = 1.0F + (f - 1.0F) / 3.0F;
               if (FiskHeroes.proxy.getMovementInput().jump()) {
                  entity.getDeltaMovement().y += (hovering ? 0.2F : 0.125F) * f - g;
               }

               if (FiskHeroes.proxy.getMovementInput().sneak()) {
                  entity.getDeltaMovement().y -= (hovering ? 0.125F : 0.075F) * f;
               }
            }
         } else if (entity.level.isClientSide && entity.onGround && !Vars.PREV_ON_GROUND.get(entity)) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.LAND);
         }

         entity.fallDistance = 0.0F;
      }
   }
}
