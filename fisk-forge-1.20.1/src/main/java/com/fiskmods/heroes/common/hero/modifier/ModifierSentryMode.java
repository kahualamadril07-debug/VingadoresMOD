package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ModifierSentryMode extends Modifier {
   public ModifierSentryMode() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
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
            && !(entity instanceof EntityIronMan)
            && Rule.ALLOW_SENTRYMODE.get(entity, hero)
            && (
               !(entity instanceof Player)
                  || ((Player)entity)
                     .mayBuild(
                        Mth.floor(entity.getX()),
                        Mth.floor(entity.getY()),
                        Mth.floor(entity.getZ()),
                        0,
                        entity.getMainHandItem()
                     )
            )) {
            if (entity.level.isClientSide) {
               for (int i = 1; i <= 4; i++) {
                  entity.setItemSlot(i, null);
               }
            } else {
               entry.dispatchSoundAtEntity(entity, SoundTrigger.EXIT);
               EntityIronMan sentry = new EntityIronMan(entity.level);
               sentry.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.yRot, entity.xRot);
               sentry.renderYawOffset = sentry.prevRenderYawOffset = entity.renderYawOffset;
               sentry.rotationYawHead = sentry.prevRotationYawHead = entity.rotationYawHead;
               sentry.yRot = sentry.yRotO = entity.yRot;
               sentry.motionX = entity.getDeltaMovement().x;
               sentry.motionY = entity.getDeltaMovement().y;
               sentry.motionZ = entity.getDeltaMovement().z;
               sentry.isAirBorne = true;
               sentry.exitTimer = 4;

               for (int i = 1; i <= 4; i++) {
                  sentry.setItemSlot(i, entity.getItemBySlot(i));
                  entity.setItemSlot(i, null);
               }

               sentry.updateWornSuit();
               sentry.setOwner(entity.getUUID().toString());
               Vars.FLYING.set(sentry, Vars.FLYING.get(entity) || !entity.onGround);
               entity.level.addFreshEntity(sentry);
               sentry.onSpawnWithEgg(null);
            }

            Vec3 vec3 = Vectors.getFrontCoordsRenderYawOffset(entity, 0.25, false);
            entity.motionX = entity.getX() - vec3.x;
            entity.motionY = entity.getY() - vec3.y;
            entity.motionZ = entity.getZ() - vec3.z;
         }
      }
   }
}
