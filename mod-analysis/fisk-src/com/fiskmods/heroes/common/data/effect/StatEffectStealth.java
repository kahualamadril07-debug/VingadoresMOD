package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

public class StatEffectStealth extends StatEffect {
   public StatEffectStealth(boolean negative) {
      super(negative);
   }

   @Override
   public void onUpdate(EntityLivingBase entity, StatusEffect status) {
      entity.func_82142_c(true);
   }

   @Override
   public void onApplied(EntityLivingBase entity, StatusEffect status) {
      for (Entity e : entity.field_70170_p.field_72996_f) {
         if (e instanceof EntityLiving) {
            EntityLiving living = (EntityLiving)e;
            if (living.func_70638_az() == entity) {
               living.func_70624_b(null);
            }
         }

         if (e instanceof EntityCreature) {
            EntityCreature creature = (EntityCreature)e;
            if (creature.func_70777_m() == entity) {
               creature.func_70784_b(null);
            }
         }
      }
   }

   @Override
   public void onRemoved(EntityLivingBase entity, StatusEffect status, boolean expired) {
      if (!SHHelper.shouldStayInvisible(entity)) {
         entity.func_82142_c(false);
      }
   }
}
