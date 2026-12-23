package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;

public class ModifierPropelledFlight extends Modifier {
   public ModifierPropelledFlight() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         if (enabled) {
            if (entity.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof Player) {
               Player player = (Player)entity;
               Vars.JETPACKING.set(entity, FiskHeroes.proxy.getMovementInput().jump() && !player.capabilities.isFlying).sync();
            }

            if (this.applyMotion(entity) || entity.motionY >= 0.0) {
               entity.fallDistance = 0.0F;
            }
         }

         SHHelper.incr(Vars.JETPACKING_TIMER, entity, 2.0F, Vars.JETPACKING.get(entity) || Vars.HOVERING.get(entity));
      }
   }

   public boolean applyMotion(LivingEntity entity) {
      if (Vars.HOVERING.get(entity)) {
         float scale = Vars.SCALE.get(entity);
         float f = Math.max(scale, 1.0F);
         if (entity.motionY < -0.15F * f) {
            entity.motionY += 0.15F * f;
         } else if (entity.motionY > 0.05F * f) {
            entity.motionY -= 0.05F * f;
         } else {
            if (scale < 1.0F) {
               scale = (1.0F - scale) / 2.0F;
            }

            entity.motionY = Mth.sin(entity.ticksExisted / 10.0F) * 0.025F * scale;
         }

         return true;
      } else if (Vars.JETPACKING.get(entity)) {
         if (entity.motionY < 0.0) {
            entity.motionY += 0.18F;
         } else {
            entity.motionY += 0.12F;
         }

         entity.moveFlying(entity.moveStrafing, entity.moveForward, 0.15F);
         return true;
      } else {
         return false;
      }
   }
}
