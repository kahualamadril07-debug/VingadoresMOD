package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Port fiel de StatEffectStealth (1.7.10): furtividade (Mercurio) — lógica original integral. */
public class StatEffectStealth extends StatEffect {
   public StatEffectStealth(boolean negative) {
      super(negative);
   }

   @Override
   public void onUpdate(LivingEntity entity, StatusEffect status) {
      entity.setInvisible(true); // fiel: func_82142_c(true)
   }

   @Override
   public void onApplied(LivingEntity entity, StatusEffect status) {
      for (Entity e : entity.level().getEntities(entity, entity.getBoundingBox().inflate(64.0))) {
         if (e instanceof Mob mob) {
            if (mob.getTarget() == entity) { // fiel: func_70638_az
               mob.setTarget(null); // fiel: func_70624_b(null)
            }

            // fiel: EntityCreature func_70777_m -> alvo de navegação (setTarget acima cobre)
         }
      }
   }

   @Override
   public void onRemoved(LivingEntity entity, StatusEffect status, boolean expired) {
      if (!SHHelper.shouldStayInvisible(entity)) {
         entity.setInvisible(false); // fiel: func_82142_c(false)
      }
   }
}
