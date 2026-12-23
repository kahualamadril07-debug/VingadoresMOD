package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.Vectors;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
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
                     .canPlayerEdit(
                        Mth.floor_double(entity.posX),
                        Mth.floor_double(entity.posY),
                        Mth.floor_double(entity.posZ),
                        0,
                        entity.getHeldItem()
                     )
            )) {
            if (entity.worldObj.isRemote) {
               for (int i = 1; i <= 4; i++) {
                  entity.setCurrentItemOrArmor(i, null);
               }
            } else {
               entry.dispatchSoundAtEntity(entity, SoundTrigger.EXIT);
               EntityIronMan sentry = new EntityIronMan(entity.worldObj);
               sentry.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
               sentry.renderYawOffset = sentry.prevRenderYawOffset = entity.renderYawOffset;
               sentry.rotationYawHead = sentry.prevRotationYawHead = entity.rotationYawHead;
               sentry.rotationYaw = sentry.prevRotationYaw = entity.rotationYaw;
               sentry.motionX = entity.motionX;
               sentry.motionY = entity.motionY;
               sentry.motionZ = entity.motionZ;
               sentry.isAirBorne = true;
               sentry.exitTimer = 4;

               for (int i = 1; i <= 4; i++) {
                  sentry.setCurrentItemOrArmor(i, entity.getEquipmentInSlot(i));
                  entity.setCurrentItemOrArmor(i, null);
               }

               sentry.updateWornSuit();
               sentry.setOwner(entity.getUniqueID().toString());
               Vars.FLYING.set(sentry, Vars.FLYING.get(entity) || !entity.onGround);
               entity.worldObj.spawnEntityInWorld(sentry);
               sentry.onSpawnWithEgg(null);
            }

            Vec3 vec3 = Vectors.getFrontCoordsRenderYawOffset(entity, 0.25, false);
            entity.motionX = entity.posX - vec3.xCoord;
            entity.motionY = entity.posY - vec3.yCoord;
            entity.motionZ = entity.posZ - vec3.zCoord;
         }
      }
   }
}
