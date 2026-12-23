package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityCreature;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;

public class StatEffectStealth extends StatEffect {
   public StatEffectStealth(boolean negative) {
      super(negative);
   }

   @Override
   public void onUpdate(LivingEntity entity, StatusEffect status) {
      entity.setInvisible(true);
   }

   @Override
   public void onApplied(LivingEntity entity, StatusEffect status) {
      for (Entity e : entity.worldObj.loadedEntityList) {
         if (e instanceof Mob) {
            Mob living = (Mob)e;
            if (living.getAttackTarget() == entity) {
               living.setAttackTarget(null);
            }
         }

         if (e instanceof PathfinderMob) {
            PathfinderMob creature = (PathfinderMob)e;
            if (creature.getEntityToAttack() == entity) {
               creature.setTarget(null);
            }
         }
      }
   }

   @Override
   public void onRemoved(LivingEntity entity, StatusEffect status, boolean expired) {
      if (!SHHelper.shouldStayInvisible(entity)) {
         entity.setInvisible(false);
      }
   }
}
